/*
 * =============================================================================
 * 文件：tools/ListTablesTool.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：列表演示工具：返回当前数据库全部表/视图的名称、描述和关联表。
 * =============================================================================
 */
package agentx.tools;

import agentx.service.SchemaProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

/**
 * 列出当前数据库全部表与视图（含中文描述 + 关联表）。
 * 数据源由 SchemaProvider 决定——MSchema 模式读实时数据库，YAML 模式读 dodo_agentx.yml。
 */
@Component
public class ListTablesTool {

    private final SchemaProvider schemaProvider;

    public ListTablesTool(SchemaProvider schemaProvider) {
        this.schemaProvider = schemaProvider;
    }

    /**
     * 查询全部表/视图清单。
     * <p>
     * 工具实现只是转发到 SchemaProvider，具体数据源由配置决定。
     */
    @Tool(name = "listTables",
            description = "列出当前数据库的全部表和视图，含描述、关联表（外键指向的其它表）。" +
                    "回答数据问题的第一步：根据用户问题与表描述，挑出相关的表，" +
                    "再用 describeTables 查看这些表的字段详情。" +
                    "关联表能帮你快速判断要 JOIN 哪些表")
    public String listTables() {
        return schemaProvider.listTables();
    }
}
