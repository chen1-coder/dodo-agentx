/*
 * =============================================================================
 * 文件：service/EmbeddingService.java
 * 这是一份：Spring 服务（向量化与 RAG 检索）
 * 实现的功能：负责问数附件文本的向量入库，以及按文件召回相关片段。
 * 启动时用 PgVector 数据源构建 PgVectorStore（1024 维、HNSW、余弦距离，表 vector_file_info）；未配置数据源或初始化失败则向量能力不可用。
 * embedAndStore 给每个分块写入 fileid 后分批入库。ragRetrieve 先压缩再扩展问题，按 fileid 过滤做相似度检索并去重；不可用、参数为空或检索异常时返回空列表。
 * =============================================================================
 */
package agentx.service;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.rag.Query;
import org.springframework.ai.rag.preretrieval.query.expansion.MultiQueryExpander;
import org.springframework.ai.rag.preretrieval.query.expansion.QueryExpander;
import org.springframework.ai.rag.preretrieval.query.transformation.CompressionQueryTransformer;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 向量化 + RAG 检索服务。
 * <p>
 * PgVectorStore (dim=1024, HNSW, COSINE) + CompressionQueryTransformer + MultiQueryExpander + topK=5 + 按 fileid 过滤。
 * <p>
 * 降级：未配置 PgVector JdbcTemplate 时向量化跳过，RAG 检索返回空。
 */
@Slf4j
@Service
public class EmbeddingService {

    private static final String VECTOR_TABLE = "vector_file_info";
    private static final int EMBEDDING_BATCH_SIZE = 9;

    @Autowired(required = false)
    @Qualifier("pgVectorJdbcTemplate")
    private JdbcTemplate pgVectorJdbcTemplate;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Autowired
    private OpenAiChatModel chatModel;

    private PgVectorStore vectorStore;

    @PostConstruct
    void init() {
        if (pgVectorJdbcTemplate == null) {
            // 未配置 PgVector 时向量能力整体降级，文件仍可走直接加载
            log.warn("[dodo-agentx] PgVector 未配置，文件向量化/RAG 不可用，文件将走直接加载路径");
            return;
        }
        try {
            JdbcTemplateHelper helper = buildStore(pgVectorJdbcTemplate, embeddingModel);
            this.vectorStore = helper.store;
            log.info("[dodo-agentx] PgVectorStore 初始化完成: 表={}", VECTOR_TABLE);
        } catch (Exception e) {
            log.error("[dodo-agentx] PgVectorStore 初始化失败，RAG 不可用: {}", e.getMessage(), e);
        }
    }

    /**
     * 向量库是否可用，上传文件时据此决定是否切块向量化。
     */
    public boolean isAvailable() {
        return vectorStore != null;
    }

    /**
     * 给每个分块写入文件元数据后分批入库。
     */
    public void embedAndStore(List<Document> documents, String fileId) {
        if (vectorStore == null) {
            log.warn("[dodo-agentx] PgVector 不可用，跳过向量化: fileId={}", fileId);
            return;
        }
        // 给每个 chunk 注入 fileid 元数据，供后续按文件过滤检索
        for (int i = 0; i < documents.size(); i++) {
            Document doc = documents.get(i);
            doc.getMetadata().put("fileid", fileId);
            doc.getMetadata().put("chunkId", i);
        }
        // 按配置的批量大小分片写入，降低单次请求压力
        for (int i = 0; i < documents.size(); i += EMBEDDING_BATCH_SIZE) {
            List<Document> batch = documents.subList(i, Math.min(i + EMBEDDING_BATCH_SIZE, documents.size()));
            vectorStore.doAdd(batch);
        }
        log.info("[dodo-agentx] 向量化完成: fileId={}, chunks={}", fileId, documents.size());
    }

    /**
     * RAG 检索：问题压缩 → 多查询扩展 → 向量召回 → topK=5 → 按 fileid 过滤去重。
     */
    public List<String> ragRetrieve(String fileId, String question) {
        if (vectorStore == null) {
            return Collections.emptyList();
        }
        if (StringUtils.isBlank(fileId) || StringUtils.isBlank(question)) {
            return Collections.emptyList();
        }

        try {
            Query query = Query.builder().text(question).build();

            ChatClient chatClient = ChatClient.builder(chatModel).build();
            // 压缩：去掉口语噪声，保留检索意图
            CompressionQueryTransformer compressor = CompressionQueryTransformer.builder()
                    .chatClientBuilder(chatClient.mutate())
                    .build();
            Query compressed = compressor.transform(query);
            log.info("[dodo-agentx] RAG 问题压缩: {}", compressed.text());

            // 扩展：生成多个查询角度，召回更全面
            QueryExpander expander = MultiQueryExpander.builder()
                    .chatClientBuilder(chatClient.mutate())
                    .numberOfQueries(3)
                    .includeOriginal(true)
                    .build();
            List<Query> expandedQueries = expander.expand(compressed);

            FilterExpressionBuilder builder = new FilterExpressionBuilder();
            // 只检索当前文件的分块，避免跨文件串内容
            Filter.Expression filter = builder.eq("fileid", fileId).build();

            List<String> results = new ArrayList<>();
            Set<String> seenIds = new HashSet<>();
            for (Query eq : expandedQueries) {
                List<Document> docs = vectorStore.similaritySearch(SearchRequest.builder()
                        .query(eq.text())
                        .topK(5)
                        .filterExpression(filter)
                        .build());
                for (Document doc : docs) {
                    // 多查询可能召回同一分块，用 id 去重
                    if (seenIds.add(doc.getId())) {
                        results.add(doc.getText());
                    }
                }
            }
            log.info("[dodo-agentx] RAG 检索完成: fileId={}, 结果数={}", fileId, results.size());
            return results;
        } catch (Exception e) {
            log.error("[dodo-agentx] RAG 检索失败: fileId={}", fileId, e);
            return Collections.emptyList();
        }
    }

    /**
     * 构建 PgVectorStore：1024 维、余弦距离、HNSW 索引，使用独立表。
     */
    private JdbcTemplateHelper buildStore(JdbcTemplate jdbc, EmbeddingModel embeddingModel) {
        PgVectorStore store = PgVectorStore.builder(jdbc, embeddingModel)
                .dimensions(1024)
                .distanceType(PgVectorStore.PgDistanceType.COSINE_DISTANCE)
                .indexType(PgVectorStore.PgIndexType.HNSW)
                .initializeSchema(true)
                .removeExistingVectorStoreTable(false)
                .vectorTableName(VECTOR_TABLE)
                .maxDocumentBatchSize(100)
                .build();
        try {
            store.afterPropertiesSet();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return new JdbcTemplateHelper(store);
    }

    private record JdbcTemplateHelper(PgVectorStore store) {
    }
}
