package app.quiz.grading;

import static org.assertj.core.api.Assertions.assertThat;

import app.quiz.grading.GradingStats.Outcome;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;

class GradingStatsTest {

    /** Clock the test can move forward. */
    static class TestClock extends Clock {
        private Instant now = Instant.parse("2026-12-15T00:00:00Z");

        void advance(Duration d) {
            now = now.plus(d);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private final TestClock clock = new TestClock();
    private final GradingStats stats = new GradingStats(clock);

    private void record(Outcome outcome, int times) {
        for (int i = 0; i < times; i++) {
            stats.record(outcome);
        }
    }

    @Test
    void countsEachOutcome() {
        record(Outcome.AI, 3);
        record(Outcome.QUOTA, 2);
        stats.record(Outcome.UNAVAILABLE);
        var snap = stats.snapshot();
        assertThat(snap.counts()).containsEntry("AI", 3L).containsEntry("QUOTA", 2L).containsEntry("UNAVAILABLE", 1L)
                .containsEntry("ERROR", 0L);
        assertThat(snap.since()).isEqualTo(Instant.parse("2026-12-15T00:00:00Z"));
    }

    @Test
    void doesNotWarnWhileWindowIsNotFull() {
        // 19 straight failures: window (20) is not full yet
        for (int i = 0; i < 19; i++) {
            assertThat(stats.record(Outcome.ERROR)).isFalse();
        }
    }

    @Test
    void warnsWhenMoreThanHalfOfLastTwentyProviderCallsFailed() {
        record(Outcome.AI, 9);
        record(Outcome.ERROR, 10);
        // 19 calls so far; the 20th makes 11 failures out of 20 (> half)
        assertThat(stats.record(Outcome.TIMEOUT)).isTrue();
    }

    @Test
    void doesNotWarnAtExactlyHalf() {
        record(Outcome.AI, 10);
        record(Outcome.ERROR, 9);
        assertThat(stats.record(Outcome.ERROR)).isFalse();
    }

    @Test
    void quotaAndUnavailableAndSelfAreNotProviderCalls() {
        record(Outcome.QUOTA, 50);
        record(Outcome.UNAVAILABLE, 50);
        record(Outcome.SELF, 50);
        assertThat(stats.snapshot().recentProviderCalls()).isZero();
        assertThat(stats.record(Outcome.AI)).isFalse();
    }

    @Test
    void invalidResponsesAreProviderCallsButNotFailures() {
        record(Outcome.INVALID, 25);
        var snap = stats.snapshot();
        assertThat(snap.recentProviderCalls()).isEqualTo(20);
        assertThat(snap.recentFailures()).isZero();
    }

    @Test
    void warningIsRateLimitedToOncePerTenMinutes() {
        record(Outcome.ERROR, 19);
        assertThat(stats.record(Outcome.ERROR)).isTrue();
        assertThat(stats.record(Outcome.ERROR)).isFalse();
        clock.advance(Duration.ofMinutes(9));
        assertThat(stats.record(Outcome.ERROR)).isFalse();
        clock.advance(Duration.ofMinutes(2));
        assertThat(stats.record(Outcome.ERROR)).isTrue();
    }

    @Test
    void windowSlidesSoRecoveryStopsTheWarnings() {
        record(Outcome.ERROR, 20);
        clock.advance(Duration.ofMinutes(11));
        record(Outcome.AI, 19);
        // the old failures have slid out of the window
        assertThat(stats.record(Outcome.AI)).isFalse();
        assertThat(stats.snapshot().recentFailures()).isZero();
    }
}
