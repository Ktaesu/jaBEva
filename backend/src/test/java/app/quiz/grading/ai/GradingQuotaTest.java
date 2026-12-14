package app.quiz.grading.ai;

import static org.assertj.core.api.Assertions.assertThat;

import app.quiz.grading.GradingProperties;
import app.quiz.grading.GradingProperties.Gemini;
import app.quiz.grading.GradingProperties.Quota;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class GradingQuotaTest {

    private static final ZoneId SEOUL = ZoneId.of("Asia/Seoul");

    static class MutableClock extends Clock {
        volatile Instant now;

        MutableClock(Instant now) {
            this.now = now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }

    private static GradingProperties props(int perIp, int global) {
        return new GradingProperties(70, 2000, 20, new Quota(perIp, global, 1, "", ""), SEOUL,
                new Gemini("", "model", "http://localhost"));
    }

    private final MutableClock clock = new MutableClock(Instant.parse("2026-12-10T03:00:00Z"));

    @Test
    void fourthRequestFromSameIpIsDenied() {
        GradingQuota q = new GradingQuota(props(3, 5), clock);

        assertThat(q.tryAcquire("1.1.1.1")).isTrue();
        assertThat(q.tryAcquire("1.1.1.1")).isTrue();
        assertThat(q.tryAcquire("1.1.1.1")).isTrue();
        assertThat(q.tryAcquire("1.1.1.1")).isFalse();
    }

    @Test
    void differentIpsHaveSeparateCounters() {
        GradingQuota q = new GradingQuota(props(1, 5), clock);

        assertThat(q.tryAcquire("1.1.1.1")).isTrue();
        assertThat(q.tryAcquire("1.1.1.1")).isFalse();
        assertThat(q.tryAcquire("2.2.2.2")).isTrue();
    }

    @Test
    void globalCapDeniesEvenForFreshIp() {
        GradingQuota q = new GradingQuota(props(3, 5), clock);

        for (int i = 0; i < 5; i++) {
            assertThat(q.tryAcquire("10.0.0." + i)).isTrue();
        }
        assertThat(q.tryAcquire("10.0.0.99")).isFalse();
    }

    @Test
    void deniedRequestDoesNotConsumeGlobalBudget() {
        GradingQuota q = new GradingQuota(props(1, 3), clock);

        assertThat(q.tryAcquire("1.1.1.1")).isTrue();
        assertThat(q.tryAcquire("1.1.1.1")).isFalse();
        assertThat(q.tryAcquire("1.1.1.1")).isFalse();
        assertThat(q.tryAcquire("2.2.2.2")).isTrue();
        assertThat(q.tryAcquire("3.3.3.3")).isTrue();
        assertThat(q.tryAcquire("4.4.4.4")).isFalse();
    }

    @Test
    void counterResetsWhenDateChangesInConfiguredZone() {
        // 2026-12-10T14:59Z is 23:59 in Seoul; 15:00Z is 00:00 of the next day.
        clock.now = Instant.parse("2026-12-10T14:59:00Z");
        GradingQuota q = new GradingQuota(props(1, 1), clock);
        assertThat(q.tryAcquire("1.1.1.1")).isTrue();
        assertThat(q.tryAcquire("1.1.1.1")).isFalse();

        clock.now = Instant.parse("2026-12-10T15:00:00Z");

        assertThat(q.tryAcquire("1.1.1.1")).isTrue();
        assertThat(q.tryAcquire("2.2.2.2")).isFalse();
    }

    @Test
    void concurrentAcquiresNeverExceedLimit() throws Exception {
        GradingQuota q = new GradingQuota(props(1000, 40), clock);
        AtomicInteger granted = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(32);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(100);
        for (int i = 0; i < 100; i++) {
            int n = i;
            pool.submit(() -> {
                try {
                    start.await();
                    if (q.tryAcquire("ip-" + (n % 7))) {
                        granted.incrementAndGet();
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        done.await();
        pool.shutdownNow();

        assertThat(granted.get()).isEqualTo(40);
    }
}
