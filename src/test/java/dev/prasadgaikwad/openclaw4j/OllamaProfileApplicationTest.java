package dev.prasadgaikwad.openclaw4j;

import dev.prasadgaikwad.openclaw4j.agent.AgentPlanner;
import dev.prasadgaikwad.openclaw4j.rag.RAGService;
import io.micrometer.observation.ObservationRegistry;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Smoke test that verifies the Spring Boot application context loads
 * successfully with the {@code ollama} profile active.
 */
@SpringBootTest
@ActiveProfiles("ollama")
@TestPropertySource(properties = {
        "openclaw4j.channel.slack.bot-token=xoxb-test-token",
        "openclaw4j.channel.slack.signing-secret=test-signing-secret",
        "spring.ai.mcp.client.enabled=false"
})
class OllamaProfileApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @MockitoBean
    private VectorStore vectorStore;

    @MockitoBean
    private DataSource dataSource;

    @MockitoBean
    private RAGService ragService;

    @Test
    @DisplayName("Application context should load successfully with ollama profile")
    void contextLoads() {
        assertThat(applicationContext.getBean(ChatClient.Builder.class)).isNotNull();
        assertThat(applicationContext.getBean(AgentPlanner.class)).isNotNull();
        assertThat(applicationContext.getBean(OllamaChatModel.class)).isNotNull();
        assertThat(applicationContext.getBeansOfType(OpenAiChatModel.class)).isEmpty();
        assertThat(applicationContext.getBean(ObservationRegistry.class)).isNotNull();
    }
}
