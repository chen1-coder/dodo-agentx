/*
 * =============================================================================
 * 文件：domain/entities/SqlResult.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：SQL 执行结果：列元数据、行数据、行数、截断标志、耗时和错误信息。
 * =============================================================================
 */
package agentx.domain.entities;

import java.util.List;
import java.util.Map;

/**
 * SQL 执行结果模型。error 为 null 表示成功，非 null 表示失败。
 *
 * @param executedSql 实际执行的 SQL（安全校验与权限改写后的最终 SQL）
 * @param columns     结果列展示名（通常是别名 label）
 * @param columnMetas 结果列元数据，用于脱敏时识别列所属表与真实字段名
 * @param rows        行数据，LinkedHashMap 保持列顺序
 * @param rowCount    返回行数
 * @param truncated   是否因达到 maxRows 上限被截断
 * @param durationMs  执行耗时（毫秒）
 * @param error       失败信息，成功时为 null
 */
public record SqlResult(String executedSql,
                        List<String> columns,
                        List<ColumnMeta> columnMetas,
                        List<Map<String, Object>> rows,
                        int rowCount,
                        boolean truncated,
                        long durationMs,
                        String error) {

    /**
     * 列元数据：label 为结果集展示名，tableName/columnName 来自 JDBC 元数据。
     */
    public record ColumnMeta(String label, String tableName, String columnName) {
    }

    /**
     * 是否执行成功，等价于 error == null。
     */
    public boolean success() {
        return error == null;
    }

    /**
     * 成功结果的静态工厂。
     */
    public static SqlResult ok(String executedSql, List<String> columns,
                               List<ColumnMeta> columnMetas,
                               List<Map<String, Object>> rows, int rowCount,
                               boolean truncated, long durationMs) {
        return new SqlResult(executedSql, columns, columnMetas, rows, rowCount, truncated, durationMs, null);
    }

    /**
     * 失败结果的静态工厂，统一填充空数据。
     */
    public static SqlResult fail(String executedSql, String error, long durationMs) {
        return new SqlResult(executedSql, List.of(), List.of(), List.of(), 0, false, durationMs, error);
    }
}
