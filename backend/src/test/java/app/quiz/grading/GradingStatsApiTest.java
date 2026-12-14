package app.quiz.grading;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.quiz.content.ContentParser;
import app.quiz.content.ContentSeeder;
import app.quiz.support.PostgresTestBase;
import java.nio.file.Paths;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** End to end: essay requests move the counters and the admin endpoint exposes them only with the token. */
@AutoConfigureMockMvc
@TestPropertySource(properties = "grading.admin-token=tok-123")
class GradingStatsApiTest extends PostgresTestBase {

    private final MockMvc mvc;
    private final ContentSeeder seeder;
    private final JdbcTemplate jdbc;

    @Autowired
    GradingStatsApiTest(MockMvc mvc, ContentSeeder seeder, JdbcTemplate jdbc) {
        this.mvc = mvc;
        this.seeder = seeder;
        this.jdbc = jdbc;
    }

    @BeforeEach
    void setUp() throws Exception {
        jdbc.execute("TRUNCATE question_stat, question, keyword, category CASCADE");
        seeder.seed(new ContentParser().parse(Paths.get(getClass().getResource("/content-fixture").toURI())));
    }

    @Test
    void essayRequestsAreCountedAndVisibleWithTheToken() throws Exception {
        long before = unavailableCount();
        mvc.perform(post("/api/questions/jwt-adv-001/essay").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"답안\",\"mode\":\"AI\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/api/admin/grading-stats").header("X-Admin-Token", "tok-123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.counts.UNAVAILABLE").value(before + 1))
                .andExpect(jsonPath("$.recentProviderCalls").isNumber())
                .andExpect(jsonPath("$.since").exists());
    }

    @Test
    void adminEndpointRejectsMissingAndWrongToken() throws Exception {
        mvc.perform(get("/api/admin/grading-stats")).andExpect(status().isForbidden());
        mvc.perform(get("/api/admin/grading-stats").header("X-Admin-Token", "wrong"))
                .andExpect(status().isForbidden());
    }

    private long unavailableCount() throws Exception {
        String body = mvc.perform(get("/api/admin/grading-stats").header("X-Admin-Token", "tok-123"))
                .andReturn().getResponse().getContentAsString();
        var m = java.util.regex.Pattern.compile("\"UNAVAILABLE\":(\\d+)").matcher(body);
        return m.find() ? Long.parseLong(m.group(1)) : 0;
    }
}
