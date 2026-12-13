package app.quiz.grading;

import static org.assertj.core.api.Assertions.assertThat;

import app.quiz.grading.ai.GeminiGradingProvider;
import app.quiz.support.PostgresTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.TestPropertySource;

/** With an API key set, the real Gemini provider must be wired into the context (startup regression). */
@TestPropertySource(properties = "grading.gemini.api-key=test-key")
class GeminiProviderWiringTest extends PostgresTestBase {

    private final ApplicationContext context;

    @Autowired
    GeminiProviderWiringTest(ApplicationContext context) {
        this.context = context;
    }

    @Test
    void geminiProviderBeanExistsWhenKeyIsSet() {
        assertThat(context.getBeansOfType(GeminiGradingProvider.class)).hasSize(1);
    }
}
