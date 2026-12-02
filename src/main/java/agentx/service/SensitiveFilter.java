/*
 * =============================================================================
 * 文件：service/SensitiveFilter.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：查询结果脱敏器：按表和列匹配敏感字段，把命中值替换为掩码。
 * =============================================================================
 */
package agentx.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import agentx.domain.entities.SqlResult.ColumnMeta;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 查询结果敏感字段脱敏。
 * <p>
 * 配置形如 sys_user.password、user_profile.id_card，内部按列名匹配：
 * SELECT 出来的列只要名字命中（忽略大小写），整列替换为 ********。
 * 注意：别名（AS xxx）改写后的列名不会被识别。
 */
@Slf4j
@Component
public class SensitiveFilter {

    private static final String MASK = "********";

    private final boolean enabled;
    /** 表.列 形式的完整敏感字段集合 */
    private final Set<String> sensitiveColumns;
    /** 仅列名形式的敏感字段集合，用于别名或元数据缺失时兜底 */
    private final Set<String> sensitiveFields;

    public SensitiveFilter(
            @Value("${data-agent.sensitive-filter.enabled:false}") boolean enabled,
            @Value("${data-agent.sensitive-filter.mask-fields:sys_user.password,user_profile.id_card}")
            List<String> fields) {
        this.enabled = enabled;
        // 统一 trim、去空、转小写，保证匹配稳定
        List<String> normalizedFields = (fields == null) ? List.of()
                : fields.stream()
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .map(String::toLowerCase)
                        .toList();
        // 含点号的按 表.列 保存；其余拆出列名单独保存
        this.sensitiveFields = normalizedFields.stream()
                .filter(s -> s.contains("."))
                .collect(Collectors.toUnmodifiableSet());
        this.sensitiveColumns = normalizedFields.stream()
                .map(s -> {
                    // 截取最后一个点后的列名，兼容带 schema 的写法
                    int dot = s.lastIndexOf('.');
                    return (dot >= 0) ? s.substring(dot + 1) : s;
                })
                .collect(Collectors.toUnmodifiableSet());
        log.info("[SensitiveFilter] enabled={}, maskFields={}, maskColumns={}", enabled, sensitiveFields, sensitiveColumns);
    }

    /**
     * 原地脱敏：优先按 JDBC 元数据识别真实字段，兜底按返回列名匹配。
     */
    public void mask(List<ColumnMeta> columnMetas, List<Map<String, Object>> rows) {
        if (!enabled || columnMetas == null || rows == null || rows.isEmpty()) {
            return;
        }
        // 先根据 JDBC 元数据找出命中的展示列，再对整列统一替换
        List<String> hitCols = columnMetas.stream()
                .filter(this::isSensitiveColumn)
                .map(ColumnMeta::label)
                .filter(c -> c != null && !c.isBlank())
                .distinct()
                .toList();
        if (hitCols.isEmpty()) {
            return;
        }
        for (Map<String, Object> row : rows) {
            for (String c : hitCols) {
                // 只替换非空值，避免把 NULL 变成掩码字符串
                if (row.get(c) != null) {
                    row.put(c, MASK);
                }
            }
        }
    }

    /**
     * 判断某个表的列是否命中脱敏规则。
     */
    public boolean isSensitiveField(String tableName, String columnName) {
        if (!enabled || columnName == null || columnName.isBlank()) {
            return false;
        }
        String col = columnName.toLowerCase();
        if (tableName != null && !tableName.isBlank()
                && sensitiveFields.contains(tableName.toLowerCase() + "." + col)) {
            return true;
        }
        return sensitiveColumns.contains(col);
    }

    /**
     * 对单个值脱敏；非敏感字段原样返回。
     */
    public Object maskValue(String tableName, String columnName, Object value) {
        return value != null && isSensitiveField(tableName, columnName) ? MASK : value;
    }

    private boolean isSensitiveColumn(ColumnMeta meta) {
        if (meta == null) {
            return false;
        }
        // 优先用真实表名+列名判断，再退回展示 label 判断
        if (isSensitiveField(meta.tableName(), meta.columnName())) {
            return true;
        }
        return meta.label() != null && sensitiveColumns.contains(meta.label().toLowerCase());
    }
}
