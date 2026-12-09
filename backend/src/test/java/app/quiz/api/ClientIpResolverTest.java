package app.quiz.api;

import static org.assertj.core.api.Assertions.assertThat;

import app.quiz.grading.GradingProperties;
import app.quiz.grading.GradingProperties.Gemini;
import app.quiz.grading.GradingProperties.Quota;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class ClientIpResolverTest {

    private static ClientIpResolver resolver(int hops) {
        return new ClientIpResolver(new GradingProperties(70, 2000, 20, new Quota(10, 200, hops),
                ZoneId.of("Asia/Seoul"), new Gemini("", "m", "u")));
    }

    private static MockHttpServletRequest request(String xff) {
        MockHttpServletRequest r = new MockHttpServletRequest();
        r.setRemoteAddr("7.7.7.7");
        if (xff != null) {
            r.addHeader("X-Forwarded-For", xff);
        }
        return r;
    }

    @Test
    void oneTrustedHopSkipsRightmostEntry() {
        assertThat(resolver(1).resolve(request("1.1.1.1, 2.2.2.2"))).isEqualTo("1.1.1.1");
    }

    @Test
    void zeroHopsTakesRightmostEntry() {
        assertThat(resolver(0).resolve(request("1.1.1.1, 2.2.2.2"))).isEqualTo("2.2.2.2");
    }

    @Test
    void spoofedLeftmostValueIsNotTrusted() {
        assertThat(resolver(1).resolve(request("6.6.6.6, 1.1.1.1, 2.2.2.2"))).isEqualTo("1.1.1.1");
    }

    @Test
    void headerShorterThanHopsFallsBackToRemoteAddr() {
        assertThat(resolver(1).resolve(request("9.9.9.9"))).isEqualTo("7.7.7.7");
    }

    @Test
    void missingHeaderFallsBackToRemoteAddr() {
        assertThat(resolver(1).resolve(request(null))).isEqualTo("7.7.7.7");
    }

    @Test
    void blankAndEmptyEntriesAreHandled() {
        assertThat(resolver(0).resolve(request(" , 3.3.3.3"))).isEqualTo("3.3.3.3");
        assertThat(resolver(1).resolve(request(" , 3.3.3.3"))).isEqualTo("7.7.7.7");
        assertThat(resolver(0).resolve(request("  "))).isEqualTo("7.7.7.7");
    }

    @Test
    void multipleHeaderLinesAreJoined() {
        MockHttpServletRequest r = request("1.1.1.1");
        r.addHeader("X-Forwarded-For", "2.2.2.2");
        assertThat(resolver(1).resolve(r)).isEqualTo("1.1.1.1");
    }
}
