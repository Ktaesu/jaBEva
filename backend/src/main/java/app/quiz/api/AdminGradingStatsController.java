package app.quiz.api;

import app.quiz.api.ApiExceptionHandler.ApiException;
import app.quiz.grading.GradingStats;
import app.quiz.grading.GradingStats.Snapshot;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operator-only view of essay grading outcomes. Disabled (404) unless {@code grading.admin-token} is set
 * (env {@code GRADING_ADMIN_TOKEN}); callers send it in {@code X-Admin-Token}. Contains counters only.
 */
@RestController
public class AdminGradingStatsController {

    private final GradingStats stats;
    private final String token;

    public AdminGradingStatsController(GradingStats stats, @Value("${grading.admin-token:}") String token) {
        this.stats = stats;
        this.token = token;
    }

    @GetMapping("/api/admin/grading-stats")
    public Snapshot stats(@RequestHeader(value = "X-Admin-Token", required = false) String given) {
        if (token == null || token.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "not_found", "not found");
        }
        if (given == null || !MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8),
                given.getBytes(StandardCharsets.UTF_8))) {
            throw new ApiException(HttpStatus.FORBIDDEN, "forbidden", "forbidden");
        }
        return stats.snapshot();
    }
}
