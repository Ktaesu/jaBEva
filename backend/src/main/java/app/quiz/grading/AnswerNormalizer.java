package app.quiz.grading;

import java.text.Normalizer;
import java.util.Locale;

public final class AnswerNormalizer {

    private AnswerNormalizer() {
    }

    /** NFKC, lowercase (Locale.ROOT), then all whitespace removed. Null is treated as empty. */
    public static String normalize(String input) {
        if (input == null) {
            return "";
        }
        String nfkc = Normalizer.normalize(input, Normalizer.Form.NFKC);
        return nfkc.toLowerCase(Locale.ROOT).replaceAll("\\s+", "");
    }
}
