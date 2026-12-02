/*
 * =============================================================================
 * 文件：domain/entities/LookupResult.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：批量表详情查询结果：命中的表列表和未找到的表名列表。
 * =============================================================================
 */
package agentx.domain.entities;

import java.util.List;

/**
 * 批量表详情查询结果
 *
 * @param found   找到的表/视图（按入参顺序）
 * @param missing 未找到的表名（按入参顺序，供 LLM 看哪些表名拼错了）
 */
public record LookupResult(List<TableEntry> found,
                           List<String> missing) {
}
