package app.quiz.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.quiz.api.ApiExceptionHandler.ApiException;
import app.quiz.grading.GradingStats;
import java.time.Clock;
import org.junit.jupiter.api.Test;

class AdminGradingStatsControllerTest {

    private final GradingStats stats = new GradingStats(Clock.systemUTC());

    private ApiException failure(String configured, String given) {
        var controller = new AdminGradingStatsController(stats, configured);
        return (ApiException) catchThrowable(() -> controller.stats(given));
    }

    private static Throwable catchThrowable(Runnable r) {
        try {
            r.run();
            return null;
        } catch (Throwable t) {
            return t;
        }
    }

    @Test
    void disabledWhenNoTokenIsConfigured() {
        assertThat(failure("", "anything")).hasMessageContaining("not found");
        assertThat(failure("", null)).isNotNull();
    }

    @Test
    void rejectsMissingOrWrongToken() {
        assertThat(failure("tok", null)).isNotNull();
        assertThat(failure("tok", "")).isNotNull();
        assertThat(failure("tok", "other")).isNotNull();
    }

    @Test
    void returnsSnapshotForTheRightToken() {
        stats.record(GradingStats.Outcome.AI);
        var controller = new AdminGradingStatsController(stats, "tok");
        assertThat(controller.stats("tok").counts()).containsEntry("AI", 1L);
    }

    @Test
    void wrongTokenDoesNotLeakTheConfiguredOne() {
        assertThatThrownBy(() -> new AdminGradingStatsController(stats, "tok-secret").stats("x"))
                .hasMessageNotContaining("tok-secret");
    }
}
