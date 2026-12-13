package app.quiz.grading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.quiz.content.ContentParser;
import app.quiz.content.ContentSeeder;
import app.quiz.grading.ai.GradingProvider;
import app.quiz.support.PostgresTestBase;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/** No API key configured and no fake provider: the app runs and AI requests fall back to self-grading. */
@AutoConfigureMockMvc
class EssayGradingNoProviderApiTest extends PostgresTestBase {

    @Autowired
    MockMvc mvc;
    @Autowired
    ContentSeeder seeder;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    ApplicationContext context;

    @BeforeEach
    void setUp() throws Exception {
        jdbc.execute("TRUNCATE question_stat, question, keyword, category CASCADE");
        seeder.seed(new ContentParser().parse(Paths.get(getClass().getResource("/content-fixture").toURI())));
    }

    @Test
    void noProviderConfiguredFallsBackWithUnavailable() throws Exception {
        assertThat(context.getBeansOfType(GradingProvider.class)).isEmpty();

        mvc.perform(post("/api/questions/jwt-adv-001/essay").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"답안\",\"mode\":\"AI\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("SELF"))
                .andExpect(jsonPath("$.fallbackReason").value("unavailable"))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.modelAnswer").isNotEmpty());
    }
}
