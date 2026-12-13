package app.quiz.api;

import app.quiz.grading.GradingProperties;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import org.springframework.stereotype.Component;

/**
 * Resolves the client IP from X-Forwarded-For, counting from the right and skipping the configured number of
 * trusted proxy hops, so client-supplied leftmost values are never trusted.
 */
@Component
public class ClientIpResolver {

    private final GradingProperties props;

    public ClientIpResolver(GradingProperties props) {
        this.props = props;
    }

    public String resolve(HttpServletRequest request) {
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
