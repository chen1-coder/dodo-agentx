/*
 * =============================================================================
 * 文件：common/datascope/DataScopeContext.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：数据权限上下文：用户 ID、数据范围和可见部门 ID 列表。
 * =============================================================================
 */
package agentx.common.datascope;

import agentx.common.enums.DataScope;

import java.util.List;

/**
 * 数据权限解析结果（DataScopeResolver 产出，DataScopeRewriter 消费）。
 */
public record DataScopeContext(Long userId, DataScope scope, List<Long> deptIdList) {
}
