package app.quiz.grading.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.content;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;
import app.quiz.grading.GradingProperties;
import app.quiz.grading.GradingProperties.Gemini;
import app.quiz.grading.GradingProperties.Quota;
import java.io.IOException;
import java.net.SocketTimeoutException;
import java.time.ZoneId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

class GeminiGradingProviderTest {

    private static final String KEY = "SECRET-KEY-123";
    private static final String BASE = "http://gemini.test/v1beta";
    private static final String URL = BASE + "/models/test-model:generateContent";

    private MockRestServiceServer server;
    private GeminiGradingProvider provider;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder().baseUrl(BASE);
        server = MockRestServiceServer.bindTo(builder).build();
        GradingProperties props = new GradingProperties(70, 2000, 20, new Quota(10, 200, 1, "", ""),
                ZoneId.of("Asia/Seoul"), new Gemini(KEY, "test-model", BASE));
        provider = new GeminiGradingProvider(props, builder.build());
    }

    private static String ok(String text) {
        String escaped = text.replace("\\", "\\\\").replace("\"", "\\\"");
        return "{\"candidates\":[{\"content\":{\"role\":\"model\",\"parts\":[{\"text\":\"" + escaped + "\"}]}}]}";
    }

    @Test
    void sendsKeyInHeaderNotInUrl() {
        server.expect(requestTo(URL))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", KEY))
                .andRespond(withSuccess(ok("{}"), MediaType.APPLICATION_JSON));

        provider.generate("sys", "usr");

        server.verify();
    }

    @Test
    void requestsJsonOutputWithTemperatureZero() {
        server.expect(requestTo(URL))
                .andExpect(header("Content-Type", org.hamcrest.Matchers.containsString("application/json")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"temperature\":0")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"responseMimeType\":\"application/json\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("\"systemInstruction\"")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("SYS-PROMPT")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("USER-PROMPT")))
                .andRespond(withSuccess(ok("{}"), MediaType.APPLICATION_JSON));

        provider.generate("SYS-PROMPT", "USER-PROMPT");

        server.verify();
    }

    @Test
    void returnsTextOfFirstCandidate() {
        String json = "{\"items\":[{\"score\":1,\"comment\":\"좋음\"}]}";
        server.expect(requestTo(URL)).andRespond(withSuccess(ok(json), MediaType.APPLICATION_JSON));

        assertThat(provider.generate("s", "u")).isEqualTo(json);
    }

    @Test
    void thoughtPartsAreIgnored() {
        String body = "{\"candidates\":[{\"content\":{\"parts\":[{\"text\":\"생각\",\"thought\":true},"
                + "{\"text\":\"{\\\"a\\\":1}\"}]}}]}";
        server.expect(requestTo(URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));

        assertThat(provider.generate("s", "u")).isEqualTo("{\"a\":1}");
    }

    @Test
    void httpErrorMapsToProviderExceptionError() {
        server.expect(requestTo(URL)).andRespond(withServerError());
        assertThatThrownBy(() -> provider.generate("s", "u")).isInstanceOfSatisfying(
                GradingProviderException.class, e -> assertThat(e.reason()).isEqualTo(GradingProviderException.Reason.ERROR));

        server.reset();
        server.expect(requestTo(URL)).andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));
        assertThatThrownBy(() -> provider.generate("s", "u")).isInstanceOfSatisfying(
                GradingProviderException.class, e -> assertThat(e.reason()).isEqualTo(GradingProviderException.Reason.ERROR));
    }

    @Test
    void emptyOrMalformedResponsesMapToError() {
        String[] bodies = {"{\"candidates\":[]}", "{}", "not json", "{\"candidates\":[{\"content\":{\"parts\":[]}}]}",
                "{\"candidates\":[{\"finishReason\":\"SAFETY\"}]}"};
        for (String body : bodies) {
            server.reset();
            server.expect(requestTo(URL)).andRespond(withSuccess(body, MediaType.APPLICATION_JSON));
            assertThatThrownBy(() -> provider.generate("s", "u")).isInstanceOfSatisfying(
                    GradingProviderException.class,
                    e -> assertThat(e.reason()).isEqualTo(GradingProviderException.Reason.ERROR));
        }
    }

    @Test
    void readTimeoutMapsToTimeout() {
        server.expect(requestTo(URL)).andRespond(withException(new SocketTimeoutException("Read timed out")));

        assertThatThrownBy(() -> provider.generate("s", "u")).isInstanceOfSatisfying(
                GradingProviderException.class, e -> assertThat(e.reason()).isEqualTo(GradingProviderException.Reason.TIMEOUT));
    }

    @Test
    void otherIoFailureMapsToError() {
        server.expect(requestTo(URL)).andRespond(withException(new IOException("connection refused")));

        assertThatThrownBy(() -> provider.generate("s", "u")).isInstanceOfSatisfying(
                GradingProviderException.class, e -> assertThat(e.reason()).isEqualTo(GradingProviderException.Reason.ERROR));
    }

    @Test
    void exceptionMessagesNeverContainApiKey() {
        server.expect(requestTo(URL)).andRespond(withServerError().body("echo " + KEY));

        assertThatThrownBy(() -> provider.generate("s", "u")).satisfies(e -> {
            for (Throwable t = e; t != null; t = t.getCause()) {
                assertThat(String.valueOf(t.getMessage())).doesNotContain(KEY);
                assertThat(t.toString()).doesNotContain(KEY);
            }
        });
    }

    @Test
    void upstreamHttpStatusIsLoggedWithoutKeyOrBody() {
        Logger logger = (Logger) LoggerFactory.getLogger(GeminiGradingProvider.class);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            server.expect(requestTo(URL)).andRespond(
                    withStatus(HttpStatus.TOO_MANY_REQUESTS).body("quota detail " + KEY));

            assertThatThrownBy(() -> provider.generate("s", "u")).isInstanceOf(GradingProviderException.class);

            assertThat(appender.list).hasSize(1);
            String message = appender.list.get(0).getFormattedMessage();
            assertThat(message).contains("429");
            assertThat(message).doesNotContain(KEY).doesNotContain("quota detail");
        } finally {
            logger.detachAppender(appender);
        }
    }

    @Test
    void propertiesToStringHidesApiKey() {
        Gemini g = new Gemini(KEY, "m", "u");
        assertThat(g.toString()).doesNotContain(KEY);
    }
}
