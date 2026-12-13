package app.quiz.grading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.quiz.content.ContentParser;
import app.quiz.content.ContentSeeder;
import app.quiz.grading.ai.GradingProvider;
import app.quiz.grading.ai.GradingProviderException;
import app.quiz.grading.ai.GradingProviderException.Reason;
import app.quiz.support.PostgresTestBase;
import java.nio.file.Paths;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Fixture rubric of jwt-adv-001 is two items: weights 60 and 40 (pass score 70). */
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
@TestPropertySource(properties = {
        "grading.quota.per-ip-per-day=2", "grading.quota.global-per-day=1000", "grading.quota.trusted-proxy-hops=1"})
class EssayGradingApiTest extends PostgresTestBase {

    private static final String ESSAY_Q = "jwt-adv-001";
    private static final String CHOICE_Q = "jwt-basic-001";
    private static final AtomicInteger IP_SEQ = new AtomicInteger();

    static class FakeProvider implements GradingProvider {
        final AtomicInteger calls = new AtomicInteger();
        final AtomicReference<Supplier<String>> behavior = new AtomicReference<>();

        @Override
        public String generate(String systemPrompt, String userPrompt) {
            calls.incrementAndGet();
            return behavior.get().get();
        }
    }

    @TestConfiguration
    static class FakeProviderConfig {
        @Bean
        FakeProvider fakeProvider() {
            return new FakeProvider();
        }
    }

    @Autowired
    MockMvc mvc;
    @Autowired
    ContentSeeder seeder;
    @Autowired
    JdbcTemplate jdbc;
    @Autowired
    FakeProvider fake;

    private String ip;

    @BeforeEach
    void setUp() throws Exception {
        jdbc.execute("TRUNCATE question_stat, question, keyword, category CASCADE");
        seeder.seed(new ContentParser().parse(Paths.get(getClass().getResource("/content-fixture").toURI())));
        fake.calls.set(0);
        fake.behavior.set(() -> scores(60, 10));
        ip = "10.1.0." + IP_SEQ.incrementAndGet();
    }

    private static String scores(int a, int b) {
        return "{\"items\":[{\"score\":" + a + ",\"comment\":\"c1\"},{\"score\":" + b + ",\"comment\":\"c2\"}]}";
    }

    private ResultActions essay(String id, String json) throws Exception {
        return essay(id, json, ip, null);
    }

    private ResultActions essay(String id, String json, String remoteIp, String xff) throws Exception {
        var req = post("/api/questions/" + id + "/essay")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json)
                .with(r -> {
                    r.setRemoteAddr(remoteIp);
                    return r;
                });
        if (xff != null) {
            req.header("X-Forwarded-For", xff);
        }
        return mvc.perform(req);
    }

    private static String ai(String text) {
        return "{\"text\":\"" + text + "\",\"mode\":\"AI\"}";
    }

    private static String fresh() {
        return "10.2.0." + IP_SEQ.incrementAndGet();
    }

    private long[] stat(String id) {
        return jdbc.queryForObject("SELECT attempts, corrects FROM question_stat WHERE question_id = ?",
                (rs, n) -> new long[] {rs.getLong(1), rs.getLong(2)}, id);
    }

    @Test
    void aiGradingSumsServerSide() throws Exception {
        fake.behavior.set(() -> scores(60, 5));

        essay(ESSAY_Q, ai("내 답안"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("AI"))
                .andExpect(jsonPath("$.fallbackReason").doesNotExist())
                .andExpect(jsonPath("$.score").value(65))
                .andExpect(jsonPath("$.correct").value(false))
                .andExpect(jsonPath("$.passScore").value(70))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].point").value("분리 이유"))
                .andExpect(jsonPath("$.items[0].weight").value(60))
                .andExpect(jsonPath("$.items[0].score").value(60))
                .andExpect(jsonPath("$.items[1].score").value(5))
                .andExpect(jsonPath("$.items[1].comment").value("c2"))
                .andExpect(jsonPath("$.modelAnswer").value("모범답안 본문."))
                .andExpect(jsonPath("$.explanation").value("해설 본문."));
    }

    @Test
    void scoreAtPassThreshold() throws Exception {
        fake.behavior.set(() -> scores(60, 10));
        essay(ESSAY_Q, ai("a")).andExpect(jsonPath("$.score").value(70)).andExpect(jsonPath("$.correct").value(true));

        fake.behavior.set(() -> scores(60, 9));
        essay(ESSAY_Q, ai("a")).andExpect(jsonPath("$.score").value(69)).andExpect(jsonPath("$.correct").value(false));
    }

    private void expectFallback(String reason) throws Exception {
        essay(ESSAY_Q, ai("a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("SELF"))
                .andExpect(jsonPath("$.fallbackReason").value(reason))
                .andExpect(jsonPath("$.score").doesNotExist())
                .andExpect(jsonPath("$.correct").doesNotExist())
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].point").value("분리 이유"))
                .andExpect(jsonPath("$.items[0].weight").value(60))
                .andExpect(jsonPath("$.items[0].score").doesNotExist())
                .andExpect(jsonPath("$.items[0].comment").doesNotExist())
                .andExpect(jsonPath("$.passScore").value(70))
                .andExpect(jsonPath("$.modelAnswer").value("모범답안 본문."))
                .andExpect(jsonPath("$.explanation").value("해설 본문."));
        assertThat(stat(ESSAY_Q)).containsExactly(0, 0);
    }

    @Test
    void overRangeScoreFallsBackWithInvalid() throws Exception {
        fake.behavior.set(() -> scores(100, 100));
        expectFallback("invalid");
    }

    @Test
    void nonJsonFallsBackWithInvalid() throws Exception {
        fake.behavior.set(() -> "죄송합니다");
        expectFallback("invalid");
    }

    @Test
    void providerTimeoutFallsBackWithTimeout() throws Exception {
        fake.behavior.set(() -> {
            throw new GradingProviderException(Reason.TIMEOUT);
        });
        expectFallback("timeout");
    }

    @Test
    void providerErrorFallsBackWithError() throws Exception {
        fake.behavior.set(() -> {
            throw new GradingProviderException(Reason.ERROR);
        });
        expectFallback("error");
    }

    @Test
    void unexpectedProviderRuntimeExceptionFallsBackWithError() throws Exception {
        fake.behavior.set(() -> {
            throw new IllegalStateException("boom");
        });
        expectFallback("error");
    }

    @Test
    void selfModeNeverCallsProviderAndNeverConsumesQuota() throws Exception {
        for (int i = 0; i < 5; i++) {
            essay(ESSAY_Q, "{\"text\":\"내 답안\",\"mode\":\"SELF\"}")
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.mode").value("SELF"))
                    .andExpect(jsonPath("$.fallbackReason").doesNotExist())
                    .andExpect(jsonPath("$.items[0].score").doesNotExist())
                    .andExpect(jsonPath("$.modelAnswer").isNotEmpty());
        }
        assertThat(fake.calls.get()).isZero();
        // quota (2 per IP) is still fully available for the same IP
        essay(ESSAY_Q, ai("a")).andExpect(jsonPath("$.mode").value("AI"));
        essay(ESSAY_Q, ai("a")).andExpect(jsonPath("$.mode").value("AI"));
        assertThat(stat(ESSAY_Q)).containsExactly(2, 2);
    }

    @Test
    void quotaExceededFallsBack() throws Exception {
        essay(ESSAY_Q, ai("a")).andExpect(jsonPath("$.mode").value("AI"));
        essay(ESSAY_Q, ai("a")).andExpect(jsonPath("$.mode").value("AI"));
        essay(ESSAY_Q, ai("a"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mode").value("SELF"))
                .andExpect(jsonPath("$.fallbackReason").value("quota"));
        assertThat(fake.calls.get()).isEqualTo(2);
    }

    @Test
    void clientIpComesFromForwardedHeaderBehindTrustedProxy() throws Exception {
        String real = "203.0.113." + IP_SEQ.incrementAndGet();
        // leftmost value is client-controlled and varies; the entry before the trusted proxy is constant
        for (int i = 0; i < 2; i++) {
            essay(ESSAY_Q, ai("a"), ip, "spoof-" + i + ", " + real + ", 9.9.9.9")
                    .andExpect(jsonPath("$.mode").value("AI"));
        }
        essay(ESSAY_Q, ai("a"), ip, "spoof-new, " + real + ", 9.9.9.9")
                .andExpect(jsonPath("$.fallbackReason").value("quota"));
        // a different real client behind the same proxy is unaffected
        essay(ESSAY_Q, ai("a"), ip, "spoof-new, 198.51.100." + IP_SEQ.incrementAndGet() + ", 9.9.9.9")
                .andExpect(jsonPath("$.mode").value("AI"));
    }

    @Test
    void statsUpdatedOnlyOnAiSuccess() throws Exception {
        essay(ESSAY_Q, "{\"text\":\"a\",\"mode\":\"SELF\"}").andExpect(status().isOk());
        assertThat(stat(ESSAY_Q)).containsExactly(0, 0);

        fake.behavior.set(() -> "not json");
        essay(ESSAY_Q, ai("a"), fresh(), null).andExpect(jsonPath("$.mode").value("SELF"));
        assertThat(stat(ESSAY_Q)).containsExactly(0, 0);

        fake.behavior.set(() -> scores(60, 10));
        essay(ESSAY_Q, ai("a"), fresh(), null).andExpect(jsonPath("$.correct").value(true));
        assertThat(stat(ESSAY_Q)).containsExactly(1, 1);

        fake.behavior.set(() -> scores(0, 0));
        essay(ESSAY_Q, ai("a"), fresh(), null).andExpect(jsonPath("$.correct").value(false));
        assertThat(stat(ESSAY_Q)).containsExactly(2, 1);
    }

    @Test
    void invalidRequestsAre400AndTouchNothing() throws Exception {
        String[] bodies = {
                "{\"mode\":\"AI\"}",
                "{\"text\":\"\",\"mode\":\"AI\"}",
                "{\"text\":\"   \",\"mode\":\"AI\"}",
                "{\"text\":\"" + "a".repeat(2001) + "\",\"mode\":\"AI\"}",
                "{\"text\":\"" + "a".repeat(2001) + "\",\"mode\":\"SELF\"}",
                "{\"text\":\"abc\"}",
                "{\"text\":\"abc\",\"mode\":\"NOPE\"}",
                "not json"};
        for (String body : bodies) {
            essay(ESSAY_Q, body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("bad_request"));
        }
        essay(CHOICE_Q, ai("abc")).andExpect(status().isBadRequest());
        assertThat(fake.calls.get()).isZero();
        assertThat(stat(ESSAY_Q)).containsExactly(0, 0);
        assertThat(stat(CHOICE_Q)).containsExactly(0, 0);
        // none of the 400s consumed this IP's quota
        essay(ESSAY_Q, ai("a")).andExpect(jsonPath("$.mode").value("AI"));
        essay(ESSAY_Q, ai("a")).andExpect(jsonPath("$.mode").value("AI"));
    }

    @Test
    void exactly2000CharsIsAccepted() throws Exception {
        essay(ESSAY_Q, ai("a".repeat(2000))).andExpect(status().isOk()).andExpect(jsonPath("$.mode").value("AI"));
    }

    @Test
    void unknownAndInactiveQuestionsAre404() throws Exception {
        essay("ghost-1", ai("a")).andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("not_found"));
        jdbc.update("UPDATE question SET active = false WHERE id = ?", ESSAY_Q);
        essay(ESSAY_Q, ai("a")).andExpect(status().isNotFound());
        assertThat(fake.calls.get()).isZero();
    }

    @Test
    void answerEndpointRejectsEssayWithPointer() throws Exception {
        mvc.perform(post("/api/questions/" + ESSAY_Q + "/answer")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"text\":\"x\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("use /essay for essay questions"));
    }

    @Test
    void answerTextIsNeverLogged(CapturedOutput output) throws Exception {
        String secret = "SECRET-ANSWER-TEXT-9f3a";
        essay(ESSAY_Q, ai(secret)).andExpect(status().isOk());
        fake.behavior.set(() -> "not json");
        essay(ESSAY_Q, ai(secret)).andExpect(status().isOk());
        fake.behavior.set(() -> {
            throw new GradingProviderException(Reason.ERROR);
        });
        essay(ESSAY_Q, ai(secret)).andExpect(status().isOk());
        essay(ESSAY_Q, "{\"text\":\"" + secret + "\",\"mode\":\"SELF\"}").andExpect(status().isOk());

        assertThat(output.getAll()).doesNotContain(secret);
    }
}
