package app.quiz.grading;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * In-memory outcome counters for essay grading, plus a health warning: if more than half of the last
 * {@value #WINDOW} AI provider calls failed (timeout or error), a WARN is logged (at most once per
 * {@value #WARN_INTERVAL_MINUTES} minutes). Counters reset on restart. Holds no answer text, keys, or IPs.
 */
@Component
public class GradingStats {

    /** What happened to one essay request. Only AI, TIMEOUT, ERROR and INVALID mean the provider was actually called. */
    public enum Outcome {
        AI, TIMEOUT, ERROR, INVALID, QUOTA, UNAVAILABLE, SELF;

        boolean providerCall() {
            return this == AI || this == TIMEOUT || this == ERROR || this == INVALID;
        }

        boolean failure() {
            return this == TIMEOUT || this == ERROR;
        }
    }

    public record Snapshot(Instant since, Map<String, Long> counts, int recentProviderCalls, int recentFailures) {
    }

    static final int WINDOW = 20;
    static final int WARN_INTERVAL_MINUTES = 10;
    private static final Logger log = LoggerFactory.getLogger(GradingStats.class);

    private final Clock clock;
    private final Instant since;
    private final EnumMap<Outcome, Long> counts = new EnumMap<>(Outcome.class);
    private final Deque<Outcome> recent = new ArrayDeque<>();
    private Instant lastWarn;

    public GradingStats(Clock clock) {
        this.clock = clock;
        this.since = clock.instant();
        for (Outcome o : Outcome.values()) {
            counts.put(o, 0L);
        }
    }

    /** Records one outcome. Returns true if this call emitted the provider-failure warning. */
    public synchronized boolean record(Outcome outcome) {
        counts.merge(outcome, 1L, Long::sum);
        if (!outcome.providerCall()) {
            return false;
        }
        recent.addLast(outcome);
        if (recent.size() > WINDOW) {
            recent.removeFirst();
        }
        if (recent.size() < WINDOW || failures() * 2 <= WINDOW) {
            return false;
        }
        Instant now = clock.instant();
        if (lastWarn != null && Duration.between(lastWarn, now).toMinutes() < WARN_INTERVAL_MINUTES) {
            return false;
        }
        lastWarn = now;
        log.warn("AI grading is failing: {} of the last {} provider calls ended in timeout/error. Check the Gemini "
                + "key, the model name (grading.gemini.model) and the free-tier limits.", failures(), WINDOW);
        return true;
    }

    public synchronized Snapshot snapshot() {
        Map<String, Long> out = new LinkedHashMap<>();
        counts.forEach((k, v) -> out.put(k.name(), v));
        return new Snapshot(since, out, recent.size(), failures());
    }

    private int failures() {
        int n = 0;
        for (Outcome o : recent) {
            if (o.failure()) {
                n++;
            }
        }
        return n;
    }
}
