/*
 * =============================================================================
 * 文件：service/bird/BirdEvalToolFactory.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：BIRD 工具工厂：为单题创建 listTables/describeTables/verifySql 工具包。
 * =============================================================================
 */
package agentx.service.bird;

import agentx.service.bird.sqlite.SqliteSchemaProvider;
import agentx.service.bird.sqlite.SqliteQueryExecutor;
import agentx.tools.DescribeTablesTool;
import agentx.tools.ListTablesTool;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

/**
 * BIRD evaluation tool factory.
 *
 * <p>The bundle intentionally contains schema inspection and one dynamic SQL
 * verifier. Production SQL safety checks, permission rewrites, and result
 * truncation remain isolated in the regular data-agent.</p>
 */
@Service
public class BirdEvalToolFactory {

    private final ObjectMapper objectMapper;

    public BirdEvalToolFactory(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public BirdToolBundle create(String sqlitePath, String reviewContext) {
        SqliteSchemaProvider schemaProvider = new SqliteSchemaProvider(sqlitePath);
        SqliteQueryExecutor executor = new SqliteQueryExecutor(sqlitePath);

        return new BirdToolBundle(
                new ListTablesTool(schemaProvider),
                new DescribeTablesTool(schemaProvider),
                new BirdVerifySqlTool(sqlitePath, executor, reviewContext, objectMapper)
        );
    }

    public String describeAllTables(String sqlitePath) {
        return new SqliteSchemaProvider(sqlitePath).describeAllTables();
    }

    public record BirdToolBundle(
            ListTablesTool listTablesTool,
            DescribeTablesTool describeTablesTool,
            BirdVerifySqlTool verifySqlTool
    ) {
    }
}
