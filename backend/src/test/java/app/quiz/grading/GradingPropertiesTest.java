package app.quiz.grading;

import static org.assertj.core.api.Assertions.assertThat;

import app.quiz.grading.GradingProperties.Quota;
import org.junit.jupiter.api.Test;

class GradingPropertiesTest {

    @Test
    void quotaToStringHidesEdgeSecret() {
        String text = new Quota(10, 350, 1, "x-vercel-forwarded-for", "s3cret-value").toString();
        assertThat(text).doesNotContain("s3cret-value").contains("edgeSecret=<set>");
    }

    @Test
    void quotaToStringShowsUnsetSecret() {
        assertThat(new Quota(10, 350, 1, "", "").toString()).contains("edgeSecret=<unset>");
    }
}
