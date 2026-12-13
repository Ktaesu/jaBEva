package app.quiz.api;

import app.quiz.grading.GradingProperties;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import org.springframework.stereotype.Component;

/**
 * Resolves the client IP. If {@code grading.quota.client-ip-header} names a header that a trusted edge proxy
 * overwrites on every request (e.g. Vercel's {@code x-vercel-forwarded-for}), its first value is used. Otherwise
 * X-Forwarded-For is read from the right, skipping the configured number of trusted proxy hops, so client-supplied
 * leftmost values are never trusted. Only configure the header when every request really passes through that proxy:
 * a client that reaches the backend directly can set it too.
 */
@Component
public class ClientIpResolver {

    private final GradingProperties props;

    public ClientIpResolver(GradingProperties props) {
        this.props = props;
    }

    public String resolve(HttpServletRequest request) {
        String headerName = props.quota().clientIpHeader();
        if (headerName != null && !headerName.isBlank()) {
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
}
