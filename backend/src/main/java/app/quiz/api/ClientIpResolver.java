package app.quiz.api;

import app.quiz.grading.GradingProperties;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Resolves the client IP.
 *
 * <p>If {@code grading.quota.client-ip-header} names a header that a trusted edge proxy overwrites on every request
 * (e.g. Vercel's {@code x-vercel-forwarded-for}), its first value is used. When {@code grading.quota.edge-secret} is
 * also set, that header is trusted only if the request carries a matching {@value #EDGE_SECRET_HEADER}; any other
 * request (a direct call that bypasses the edge, or a mismatched secret) is keyed by its socket address, never by
 * client-controlled headers, so direct callers share one bucket instead of forging their own.
 *
 * <p>Without a configured header, X-Forwarded-For is read from the right, skipping the configured number of trusted
 * proxy hops, so client-supplied leftmost values are never trusted.
 */
@Component
public class ClientIpResolver {

    public static final String EDGE_SECRET_HEADER = "X-Edge-Secret";
    private static final Logger log = LoggerFactory.getLogger(ClientIpResolver.class);
    private static final long WARN_INTERVAL_MILLIS = 10 * 60 * 1000L;

    private final GradingProperties props;
    private final AtomicLong lastWarn = new AtomicLong();

    public ClientIpResolver(GradingProperties props) {
        this.props = props;
    }

    public String resolve(HttpServletRequest request) {
        String headerName = props.quota().clientIpHeader();
        if (headerName != null && !headerName.isBlank()) {
            String secret = props.quota().edgeSecret();
            if (secret != null && !secret.isEmpty() && !secretMatches(secret, request.getHeader(EDGE_SECRET_HEADER))) {
                warnOnceInAWhile(request, headerName.strip());
                return request.getRemoteAddr();
            }
            String first = request.getHeader(headerName.strip());
            if (first != null) {
                first = first.split(",", 2)[0].strip();
                if (!first.isEmpty()) {
                    return first;
                }
            }
        }
        String header = String.join(",", Collections.list(request.getHeaders("X-Forwarded-For")));
        if (!header.isBlank()) {
            String[] parts = header.split(",", -1);
            int index = parts.length - 1 - props.quota().trustedProxyHops();
            if (index >= 0 && !parts[index].isBlank()) {
                return parts[index].strip();
            }
        }
        return request.getRemoteAddr();
    }

    private static boolean secretMatches(String expected, String actual) {
        if (actual == null) {
            return false;
        }
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), actual.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * A request that carries the edge's IP header but not a valid secret means either a direct caller forging the
     * header or the secrets on the edge and here differ. Log at most once per interval and never log either secret.
     */
    private void warnOnceInAWhile(HttpServletRequest request, String clientIpHeader) {
        if (request.getHeader(clientIpHeader) == null) {
            return;
        }
        long now = System.currentTimeMillis();
        long last = lastWarn.get();
        if (now - last >= WARN_INTERVAL_MILLIS && lastWarn.compareAndSet(last, now)) {
            log.warn("Request has {} but no matching {}; keying by socket address. If this is real traffic through the "
                    + "edge, the edge secret and grading.quota.edge-secret differ.", clientIpHeader, EDGE_SECRET_HEADER);
        }
    }
}
