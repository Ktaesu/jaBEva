package app.quiz.grading;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AnswerNormalizerTest {

    @Test
    void trimsLowercasesAndRemovesInnerWhitespace() {
        assertThat(AnswerNormalizer.normalize("  HS 256 ")).isEqualTo("hs256");
    }

    @Test
    void foldsFullWidthCharacters() {
        assertThat(AnswerNormalizer.normalize("ＨＳ２５６")).isEqualTo("hs256");
    }

    @Test
    void removesFullWidthSpaceAndTabsAndNewlines() {
        assertThat(AnswerNormalizer.normalize("H　S\t2\n56")).isEqualTo("hs256");
    }

    @Test
    void emptyAndNullBecomeEmpty() {
        assertThat(AnswerNormalizer.normalize("")).isEmpty();
        assertThat(AnswerNormalizer.normalize(null)).isEmpty();
    }
}
