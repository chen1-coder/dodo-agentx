/*
 * =============================================================================
 * 文件：DodoAgentxApplication.java
 * 这是一份：Agentx 项目源码文件
 * 实现的功能：Spring Boot 启动类：扫描 agentx.mapper 与 agentx.sys.mapper，开启定时任务，是 dodo-agentx 的入口。
 * =============================================================================
 */
package agentx;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * dodo-agentx 启动类。
 * <p>
 * 基于 spring-ai-agentx 框架开发的豆豆智能助手
 */
@SpringBootApplication
@MapperScan({
        "agentx.mapper",
        "agentx.sys.mapper"
})
@EnableScheduling
public class DodoAgentxApplication {

    public static void main(String[] args) {
        SpringApplication.run(DodoAgentxApplication.class, args);
    }
}
