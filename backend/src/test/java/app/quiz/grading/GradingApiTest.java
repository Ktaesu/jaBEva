package app.quiz.grading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.quiz.content.ContentParser;
import app.quiz.content.ContentSeeder;
import app.quiz.support.PostgresTestBase;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@AutoConfigureMockMvc
class GradingApiTest extends PostgresTestBase {

    private static final String CHOICE_Q = "jwt-basic-001";
    private static final String SHORT_Q = "jwt-inter-001";
    private static final String ESSAY_Q = "jwt-adv-001";

    @Autowired
    MockMvc mvc;

    @Autowired
    ContentSeeder seeder;

    @Autowired
    JdbcTemplate jdbc;

    @BeforeEach
    void setUp() throws Exception {
        jdbc.execute("TRUNCATE question_stat, question, keyword, category CASCADE");
        seeder.seed(new ContentParser().parse(Paths.get(getClass().getResource("/content-fixture").toURI())));
    }

    private ResultActions answer(String id, String json) throws Exception {
        return mvc.perform(post("/api/questions/" + id + "/answer")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json));
    }

    private long[] stat(String id) {
        return jdbc.queryForObject("SELECT attempts, corrects FROM question_stat WHERE question_id = ?",
                (rs, n) -> new long[] {rs.getLong(1), rs.getLong(2)}, id);
    }

    @Test
    void correctChoice() throws Exception {
        answer(CHOICE_Q, "{\"choiceId\":\"a\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.correctChoiceId").value("a"))
                .andExpect(jsonPath("$.explanation").isNotEmpty())
                .andExpect(jsonPath("$.acceptedAnswers").doesNotExist());
        assertThat(stat(CHOICE_Q)).containsExactly(1, 1);
    }

    @Test
    void wrongChoiceRevealsCorrectOne() throws Exception {
        answer(CHOICE_Q, "{\"choiceId\":\"b\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false))
                .andExpect(jsonPath("$.correctChoiceId").value("a"))
                .andExpect(jsonPath("$.explanation").isNotEmpty());
        assertThat(stat(CHOICE_Q)).containsExactly(1, 0);
    }

    @Test
    void shortAnswerVariantsAreCorrect() throws Exception {
        for (String text : List.of(" hs256 ", "HS256", "ＨＳ２５６")) {
            answer(SHORT_Q, "{\"text\":\"" + text + "\"}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.correct").value(true))
                    .andExpect(jsonPath("$.acceptedAnswers[0]").value("HS256"))
                    .andExpect(jsonPath("$.explanation").isNotEmpty())
                    .andExpect(jsonPath("$.correctChoiceId").doesNotExist());
        }
        assertThat(stat(SHORT_Q)).containsExactly(3, 3);
    }

    @Test
    void wrongShortAnswerIsIncorrect() throws Exception {
        answer(SHORT_Q, "{\"text\":\"RS256\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false));
        assertThat(stat(SHORT_Q)).containsExactly(1, 0);
    }

    @Test
    void invalidSubmissionsAre400AndLeaveStatsUntouched() throws Exception {
        String tooLong = "a".repeat(201);
        List<String[]> cases = List.of(
                new String[] {CHOICE_Q, "{}"},
                new String[] {CHOICE_Q, "{\"choiceId\":\"zzz\"}"},
                new String[] {CHOICE_Q, "{\"choiceId\":\"\"}"},
                new String[] {SHORT_Q, "{}"},
                new String[] {SHORT_Q, "{\"text\":\"\"}"},
                new String[] {SHORT_Q, "{\"text\":\"   \"}"},
                new String[] {SHORT_Q, "{\"text\":\"" + tooLong + "\"}"},
                new String[] {ESSAY_Q, "{\"text\":\"anything\"}"},
                new String[] {SHORT_Q, "not json"});
        for (String[] c : cases) {
            answer(c[0], c[1])
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("bad_request"))
                    .andExpect(jsonPath("$.message").isNotEmpty());
        }
        answer(ESSAY_Q, "{\"text\":\"x\"}").andExpect(jsonPath("$.message").value("use /essay for essay questions"));
        for (String id : List.of(CHOICE_Q, SHORT_Q, ESSAY_Q)) {
            assertThat(stat(id)).containsExactly(0, 0);
        }
    }

    @Test
    void boundary200CharsIsAccepted() throws Exception {
        answer(SHORT_Q, "{\"text\":\"" + "a".repeat(200) + "\"}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false));
    }

    @Test
    void unknownAndInactiveQuestionsAre404() throws Exception {
        answer("ghost-1", "{\"choiceId\":\"a\"}")
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("not_found"));

        jdbc.update("UPDATE question SET active = false WHERE id = ?", CHOICE_Q);
        answer(CHOICE_Q, "{\"choiceId\":\"a\"}").andExpect(status().isNotFound());
        assertThat(stat(CHOICE_Q)).containsExactly(0, 0);
    }

    @Test
    void concurrentSubmissionsLoseNoUpdates() throws Exception {
        int total = 100;
        int correctCount = 0;
        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<Integer>> futures = new ArrayList<>();
        for (int i = 0; i < total; i++) {
            String choice = i % 3 == 0 ? "a" : "b";
            if (i % 3 == 0) {
                correctCount++;
            }
            futures.add(pool.submit(() -> {
                start.await();
                return answer(CHOICE_Q, "{\"choiceId\":\"" + choice + "\"}")
                        .andReturn().getResponse().getStatus();
            }));
        }
        start.countDown();
        for (Future<Integer> f : futures) {
            assertThat(f.get()).isEqualTo(200);
        }
        pool.shutdown();

        assertThat(stat(CHOICE_Q)).containsExactly(total, correctCount);
    }
}
