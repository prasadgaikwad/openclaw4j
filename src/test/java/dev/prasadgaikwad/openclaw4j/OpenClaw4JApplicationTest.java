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
 * successfully.
 *
 * <p>
 * We mock heavyweight infrastructure beans (VectorStore, DataSource,
 * RAGService)
 * so that this test can run without a running PostgreSQL or Ollama instance.
 * {@code @MockitoBean} is the modern replacement for the deprecated
 * {@code @MockBean}.
 * </p>
 */
@SpringBootTest
@ActiveProfiles("openai")
@TestPropertySource(properties = {
        "openclaw4j.channel.slack.bot-token=xoxb-test-token",
        "openclaw4j.channel.slack.signing-secret=test-signing-secret",
        "spring.ai.openai.api-key=test",
        "spring.ai.mcp.client.enabled=false"
})
class OpenClaw4JApplicationTest {

    @Autowired
    private ApplicationContext applicationContext;

    @MockitoBean
    private VectorStore vectorStore;

    @MockitoBean
    private DataSource dataSource;

    @MockitoBean
    private RAGService ragService;

    @Test
    @DisplayName("Application context should load successfully with openai profile")
    void contextLoads() {
        assertThat(applicationContext.getBean(ChatClient.Builder.class)).isNotNull();
        assertThat(applicationContext.getBean(AgentPlanner.class)).isNotNull();
        assertThat(applicationContext.getBean(OpenAiChatModel.class)).isNotNull();
        assertThat(applicationContext.getBeansOfType(OllamaChatModel.class)).isEmpty();
        assertThat(applicationContext.getBean(ObservationRegistry.class)).isNotNull();
    }
}
