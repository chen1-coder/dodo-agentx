/*
 * =============================================================================
 * 文件：service/SchemaProvider.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：Schema 数据源接口：定义列出表和查看表详情两个能力，供 MSchema/YAML 实现。
 * =============================================================================
 */
package agentx.service;

import java.util.List;

/**
 * Schema 数据源统一接口（策略模式）。
 * <p>
 * MSchema 模式实时自省数据库，YAML 模式读取静态字典；
 * 上层工具只依赖本接口，因此切换数据源不影响 ListTablesTool / DescribeTablesTool。
 */
public interface SchemaProvider {

    /**
     * 列出全部表/视图（含描述 + 关联表）。
     */
    String listTables();

    /**
     * 查看指定表的字段详情。
     *
     * @param tableNames 表名列表（逗号分隔或 List）
     */
    String describeTables(List<String> tableNames);
}
