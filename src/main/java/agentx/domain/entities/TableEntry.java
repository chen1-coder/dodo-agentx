/*
 * =============================================================================
 * 文件：domain/entities/TableEntry.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：表/视图内存视图：表名、描述、是否视图、字段和外键关联表。
 * =============================================================================
 */
package agentx.domain.entities;

import agentx.domain.entities.SchemaCatalog.ColumnDesc;
import agentx.domain.entities.SchemaCatalog.FkDesc;
import agentx.domain.entities.SchemaCatalog.TableDesc;

import java.util.List;
import java.util.Map;

/**
 * 表/视图的完整内存视图
 *
 * @param name          表/视图名
 * @param desc          原始 TableDesc
 * @param view          是否视图
 * @param relatedTables 外键指向的其它表（去重排序）
 */
public record TableEntry(String name,
                         TableDesc desc,
                         boolean view,
                         List<String> relatedTables) {

    /**
     * 表/视图的字段定义。
     */
    public Map<String, ColumnDesc> columns() {
        return desc.columns();
    }

    /**
     * 表/视图的外键关系。
     */
    public List<FkDesc> foreignKeys() {
        return desc.foreignKeys();
    }

    /**
     * 表/视图描述，空描述返回空串而不是 null。
     */
    public String description() {
        return desc.description() == null ? "" : desc.description();
    }
}
