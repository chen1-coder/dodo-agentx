/*
 * =============================================================================
 * 文件：service/bird/sqlite/SqliteSchemaProvider.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：SQLite schema 探查器：读取 BIRD SQLite 库的表、字段、外键和示例值。
 * =============================================================================
 */
package agentx.service.bird.sqlite;

import agentx.domain.entities.Mschema;
import agentx.domain.entities.Mschema.FieldDef;
import agentx.domain.entities.Mschema.FkDef;
import agentx.domain.entities.Mschema.TableDef;
import agentx.service.SchemaProvider;
import agentx.service.bird.sqlite.BirdDatabaseDescriptionLoader.ColumnDescription;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * SQLite schema 探查器（BIRD 评测用）。
 */
@Slf4j
public class SqliteSchemaProvider implements SchemaProvider {

    private static final String LIST_TABLES_SQL =
            "SELECT name, type FROM sqlite_master " +
                    "WHERE type IN ('table', 'view') AND name NOT LIKE 'sqlite_%' ORDER BY name";
    private static final int MAX_EXAMPLE_VALUES = 5;

    private final String jdbcUrl;
    private final String sqlitePath;
    private final String dbId;
    private Map<String, Map<String, ColumnDescription>> descriptions;
    private Mschema schema;

    public SqliteSchemaProvider(String sqlitePath) {
        this.jdbcUrl = "jdbc:sqlite:" + sqlitePath;
        this.sqlitePath = sqlitePath;
        this.dbId = deriveDbId(sqlitePath);
    }

    /**
     * 列出 SQLite 中的全部表/视图。
     */
    @Override
    public String listTables() {
        Mschema current = schema();
        if (current.tables().isEmpty()) {
            return "Schema is empty. The SQLite file may contain no tables or the path may be wrong.";
        }
        return BirdMschemaFormatter.formatTableList(current);
    }

    /**
     * 输出指定表详情，未找到的表名单独提示。
     */
    @Override
    public String describeTables(List<String> tableNames) {
        if (tableNames == null || tableNames.isEmpty()) {
            return "tableNames is empty. Provide exact table names, or call listTables first.";
        }

        Mschema current = schema();
        List<String> found = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String name : tableNames) {
            String trimmed = name == null ? "" : name.trim();
            if (current.tables().containsKey(trimmed)) {
                found.add(trimmed);
            } else if (!trimmed.isEmpty()) {
                missing.add(trimmed);
            }
        }

        if (found.isEmpty()) {
            return "No matching tables found: " + String.join(", ", missing)
                    + ". Call listTables and use exact table names.";
        }

        StringBuilder sb = new StringBuilder(BirdMschemaFormatter.formatTables(current, found));
        if (!missing.isEmpty()) {
            sb.append("\n\nMissing tables skipped: ").append(String.join(", ", missing))
                    .append(". Call listTables to verify exact names.");
        }
        return sb.toString().trim();
    }

    /**
     * 输出全部表详情，供 baseline 把完整 schema 内嵌进提示词。
     */
    public String describeAllTables() {
        Mschema current = schema();
        if (current.tables().isEmpty()) {
            return "Schema is empty. The SQLite file may contain no tables or the path may be wrong.";
        }
        return BirdMschemaFormatter.formatTables(current, List.copyOf(current.tables().keySet()));
    }

    /**
     * 懒加载 schema，只在第一次访问时读取 SQLite。
     */
    private Mschema schema() {
        if (schema == null) {
            schema = readSchema();
        }
        return schema;
    }

    /**
     * 读取全部表、字段、外键和示例值，组装成 Mschema。
     */
    private Mschema readSchema() {
        try (Connection conn = openReadOnly();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(LIST_TABLES_SQL)) {

            Map<String, TableDef> tables = new LinkedHashMap<>();
            while (rs.next()) {
                String tableName = rs.getString("name");
                tables.put(tableName, new TableDef("", new LinkedHashMap<>()));
            }

            for (String tableName : tables.keySet()) {
                Map<String, FieldDef> fields = tables.get(tableName).fields();
                for (ColumnDef c : readColumns(conn, tableName)) {
                    ColumnDescription desc = description(tableName, c.name);
                    fields.put(c.name, new FieldDef(
                            c.type,
                            c.pk,
                            !c.notNull,
                            desc.formattedComment(c.name),
                            fetchExamples(conn, tableName, c.name, c.type)
                    ));
                }
            }

            List<FkDef> fks = new ArrayList<>();
            for (String tableName : tables.keySet()) {
                fks.addAll(readForeignKeys(conn, tableName));
            }
            return new Mschema(dbId, tables, fks);
        } catch (SQLException e) {
            log.warn("[bird-eval] sqlite schema 读取失败: {}", e.getMessage());
            return new Mschema(dbId, Map.of(), List.of());
        }
    }

    /**
     * 通过 PRAGMA table_info 读取列名、类型、非空和主键信息。
     */
    private List<ColumnDef> readColumns(Connection conn, String tableName) throws SQLException {
        List<ColumnDef> cols = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + quoteIdent(tableName) + ")")) {
            while (rs.next()) {
                cols.add(new ColumnDef(
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getInt("notnull") == 1,
                        rs.getInt("pk") > 0));
            }
        }
        return cols;
    }

    /**
     * 通过 PRAGMA foreign_key_list 读取外键；未显式指定目标列时回填父表主键。
     */
    private List<FkDef> readForeignKeys(Connection conn, String tableName) throws SQLException {
        List<FkDef> fks = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA foreign_key_list(" + quoteIdent(tableName) + ")")) {
            // PRAGMA foreign_key_list 列顺序：id(1), seq(2), table(3), from(4), to(5), on_update(6), on_delete(7), match(8)
            // 不用列名取，"from"/"to" 在某些 sqlite-jdbc 版本里取不到
            while (rs.next()) {
                String refTable = rs.getString(3);
                String fromCol = rs.getString(4);
                String toCol = rs.getString(5);
                if (refTable == null || fromCol == null) {
                    continue;
                }
                // to 为 NULL 表示 FK 引用父表主键但未显式指定列名（SQLite 默认指向 PK）
                if (toCol == null) {
                    toCol = resolvePrimaryKeyColumn(conn, refTable);
                }
                if (toCol != null) {
                    fks.add(new FkDef(tableName, fromCol, refTable, toCol));
                }
            }
        }
        return fks;
    }

    /**
     * 解析父表主键列。
     */
    private static String resolvePrimaryKeyColumn(Connection conn, String tableName) throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("PRAGMA table_info(" + quoteIdent(tableName) + ")")) {
            while (rs.next()) {
                if (rs.getInt("pk") > 0) {
                    return rs.getString("name");
                }
            }
        }
        return null;
    }

    /**
     * 读取指定列描述，缺失时返回空描述。
     */
    private ColumnDescription description(String tableName, String columnName) {
        Map<String, ColumnDescription> tableDescriptions = descriptions().get(tableName);
        if (tableDescriptions == null) {
            return ColumnDescription.empty();
        }
        return tableDescriptions.getOrDefault(columnName, ColumnDescription.empty());
    }

    /**
     * 懒加载 database_description 列描述。
     */
    private Map<String, Map<String, ColumnDescription>> descriptions() {
        if (descriptions == null) {
            descriptions = BirdDatabaseDescriptionLoader.load(sqlitePath);
        }
        return descriptions;
    }

    /**
     * 只对文本字段采集示例值：取 distinct，最多 5 条，与生产 M-Schema 的采样策略保持一致。
     */
    private List<String> fetchExamples(Connection conn, String tableName, String colName, String type) {
        if (!isTextType(type)) {
            return List.of();
        }
        String sql = "SELECT DISTINCT " + quoteIdent(colName)
                + " FROM " + quoteIdent(tableName)
                + " WHERE " + quoteIdent(colName) + " IS NOT NULL LIMIT " + MAX_EXAMPLE_VALUES;
        List<String> values = new ArrayList<>();
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Object v = rs.getObject(1);
                if (v != null) {
                    String s = String.valueOf(v);
                    if (!s.isEmpty()) {
                        values.add(s);
                    }
                }
            }
        } catch (SQLException e) {
            log.debug("[bird-eval] 示例值采集失败 {}.{}: {}", tableName, colName, e.getMessage());
            return List.of();
        }
        return values;
    }

    /**
     * 打开只读 SQLite 连接；只读设置失败仅记日志不影响继续。
     */
    private Connection openReadOnly() throws SQLException {
        Connection conn = DriverManager.getConnection(jdbcUrl);
        try {
            conn.setReadOnly(true);
        } catch (SQLException e) {
            log.debug("[bird-eval] sqlite setReadOnly 失败，忽略：{}", e.getMessage());
        }
        return conn;
    }

    /**
     * 判断 SQLite 声明类型是否按文本处理。
     */
    private static boolean isTextType(String type) {
        if (type == null) {
            return true;
        }
        String t = type.toUpperCase();
        return t.contains("CHAR") || t.contains("TEXT") || t.contains("CLOB") || t.isBlank();
    }

    /**
     * SQLite 标识符双引号转义。
     */
    private static String quoteIdent(String name) {
        return "\"" + name.replace("\"", "\"\"") + "\"";
    }

    /**
     * 从 sqlite 文件路径推导数据库 ID（文件名去扩展名）。
     */
    private static String deriveDbId(String sqlitePath) {
        String normalized = sqlitePath.replace('\\', '/');
        int slash = normalized.lastIndexOf('/');
        String file = slash >= 0 ? normalized.substring(slash + 1) : normalized;
        int dot = file.lastIndexOf('.');
        return dot > 0 ? file.substring(0, dot) : file;
    }

    private record ColumnDef(String name, String type, boolean notNull, boolean pk) {
    }
}
