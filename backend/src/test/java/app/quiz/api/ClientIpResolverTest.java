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
        return resolver(hops, "");
    }

    private static ClientIpResolver resolver(int hops, String clientIpHeader) {
        return resolver(hops, clientIpHeader, "");
    }

    private static ClientIpResolver resolver(int hops, String clientIpHeader, String edgeSecret) {
        return new ClientIpResolver(new GradingProperties(70, 2000, 20, new Quota(10, 200, hops, clientIpHeader, edgeSecret),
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
    void configuredClientIpHeaderWinsOverForwardedFor() {
        MockHttpServletRequest r = request("6.6.6.6, 1.1.1.1");
        r.addHeader("X-Vercel-Forwarded-For", "4.4.4.4");
        assertThat(resolver(1, "x-vercel-forwarded-for").resolve(r)).isEqualTo("4.4.4.4");
    }

    @Test
    void configuredClientIpHeaderIgnoresForgedForwardedFor() {
        MockHttpServletRequest r = request("5.6.7.8, 1.2.3.4");
        r.addHeader("X-Vercel-Forwarded-For", "4.4.4.4");
        assertThat(resolver(1, "X-Vercel-Forwarded-For").resolve(r)).isEqualTo("4.4.4.4");
    }

    @Test
    void configuredClientIpHeaderTakesFirstValueAndTrims() {
        MockHttpServletRequest r = request(null);
        r.addHeader("X-Vercel-Forwarded-For", " 4.4.4.4 , 5.5.5.5");
        assertThat(resolver(1, "x-vercel-forwarded-for").resolve(r)).isEqualTo("4.4.4.4");
    }

    @Test
    void missingOrBlankConfiguredHeaderFallsBackToForwardedFor() {
        assertThat(resolver(1, "x-vercel-forwarded-for").resolve(request("1.1.1.1, 2.2.2.2"))).isEqualTo("1.1.1.1");
        MockHttpServletRequest r = request("1.1.1.1, 2.2.2.2");
        r.addHeader("X-Vercel-Forwarded-For", "  ");
        assertThat(resolver(1, "x-vercel-forwarded-for").resolve(r)).isEqualTo("1.1.1.1");
    }

    @Test
    void headerIsIgnoredWhenNotConfigured() {
        MockHttpServletRequest r = request("1.1.1.1, 2.2.2.2");
        r.addHeader("X-Vercel-Forwarded-For", "4.4.4.4");
        assertThat(resolver(1).resolve(r)).isEqualTo("1.1.1.1");
    }

    @Test
    void multipleHeaderLinesAreJoined() {
        MockHttpServletRequest r = request("1.1.1.1");
        r.addHeader("X-Forwarded-For", "2.2.2.2");
        assertThat(resolver(1).resolve(r)).isEqualTo("1.1.1.1");
    }

    private static MockHttpServletRequest viaEdge(String secretHeader) {
        MockHttpServletRequest r = request("6.6.6.6, 1.1.1.1");
        r.addHeader("X-Vercel-Forwarded-For", "4.4.4.4");
        if (secretHeader != null) {
            r.addHeader("X-Edge-Secret", secretHeader);
        }
        return r;
    }

    @Test
    void clientIpHeaderIsTrustedWhenEdgeSecretMatches() {
        assertThat(resolver(1, "x-vercel-forwarded-for", "s3cret").resolve(viaEdge("s3cret"))).isEqualTo("4.4.4.4");
    }

    @Test
    void wrongEdgeSecretFallsBackToRemoteAddrNotForwardedFor() {
        assertThat(resolver(1, "x-vercel-forwarded-for", "s3cret").resolve(viaEdge("nope"))).isEqualTo("7.7.7.7");
    }

    @Test
    void missingEdgeSecretFallsBackToRemoteAddrNotForwardedFor() {
        assertThat(resolver(1, "x-vercel-forwarded-for", "s3cret").resolve(viaEdge(null))).isEqualTo("7.7.7.7");
    }

    @Test
    void emptyEdgeSecretHeaderNeverMatches() {
        assertThat(resolver(1, "x-vercel-forwarded-for", "s3cret").resolve(viaEdge(""))).isEqualTo("7.7.7.7");
    }

    @Test
    void directRequestWithoutSecretIgnoresForwardedFor() {
        assertThat(resolver(1, "x-vercel-forwarded-for", "s3cret").resolve(request("1.1.1.1, 2.2.2.2"))).isEqualTo("7.7.7.7");
    }

    @Test
    void edgeSecretIsIgnoredWhenClientIpHeaderIsNotConfigured() {
        assertThat(resolver(1, "", "s3cret").resolve(viaEdge("nope"))).isEqualTo("6.6.6.6");
    }
}
