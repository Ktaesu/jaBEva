package app.quiz.grading.ai;

import app.quiz.grading.GradingProperties;
import java.time.Clock;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Component;

/** In-memory daily AI-grading budget: per client IP and global. Resets when the date changes in the configured zone. */
@Component
public class GradingQuota {

    private final GradingProperties props;
    private final Clock clock;

    private final Map<String, Integer> perIp = new HashMap<>();
    private LocalDate day;
    private int global;

    public GradingQuota(GradingProperties props, Clock clock) {
        this.props = props;
        this.clock = clock;
    }

    /** Takes one unit from both budgets if both have room; otherwise takes nothing. */
    public synchronized boolean tryAcquire(String clientIp) {
        LocalDate today = LocalDate.ofInstant(clock.instant(), props.zone());
        if (!today.equals(day)) {
            day = today;
            perIp.clear();
            global = 0;
        }
        int used = perIp.getOrDefault(clientIp, 0);
        if (used >= props.quota().perIpPerDay() || global >= props.quota().globalPerDay()) {
            return false;
        }
        perIp.put(clientIp, used + 1);
        global++;
        return true;
    }
}
