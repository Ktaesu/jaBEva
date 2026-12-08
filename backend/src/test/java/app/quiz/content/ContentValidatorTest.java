package app.quiz.content;

import static org.assertj.core.api.Assertions.assertThat;

import app.quiz.content.ContentModel.*;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ContentValidatorTest {

    private final ContentValidator validator = new ContentValidator();

    private static final List<CategoryDef> CATS = List.of(new CategoryDef("auth", "인증", 1));
    private static final List<KeywordDef> KWS = List.of(new KeywordDef("jwt", "auth", "JWT", 1, "요약"));

    private static QuestionDef choice(String id, String correct) {
        return new QuestionDef(id, "jwt", Level.BASIC, QType.CHOICE, "문제", "해설",
                List.of(new Choice("a", "A"), new Choice("b", "B")), correct, null, null, null, "h");
    }

    private static QuestionDef shortQ(String id, List<String> accepted) {
        return new QuestionDef(id, "jwt", Level.INTERMEDIATE, QType.SHORT, "문제", "해설",
                null, null, accepted, null, null, "h");
    }

    private static QuestionDef essay(String id, int w1, int w2) {
        return new QuestionDef(id, "jwt", Level.ADVANCED, QType.ESSAY, "문제", "해설",
                null, null, null, List.of(new RubricItem("p1", w1), new RubricItem("p2", w2)), "모범", "h");
    }

    private List<String> validate(QuestionDef... qs) {
        return validator.validate(new ContentSet(CATS, KWS, List.of(qs)));
    }

    @Test
    void validSetHasNoErrors() {
        assertThat(validate(choice("c1", "a"), shortQ("s1", List.of("HS256")), essay("e1", 60, 40))).isEmpty();
    }

    @Test
    void duplicateQuestionIdIsReported() {
        assertThat(validate(choice("dup", "a"), shortQ("dup", List.of("x"))))
                .anyMatch(m -> m.contains("duplicate id") && m.contains("dup"));
    }

    @Test
    void duplicateKeywordAndCategoryIdsAreReported() {
        List<KeywordDef> kws = new ArrayList<>(KWS);
        kws.add(new KeywordDef("jwt", "auth", "JWT2", 2, "x"));
        List<CategoryDef> cats = new ArrayList<>(CATS);
        cats.add(new CategoryDef("auth", "again", 2));

        List<String> errors = validator.validate(new ContentSet(cats, kws, List.of()));

        assertThat(errors).filteredOn(m -> m.contains("duplicate id")).hasSize(2);
    }

    @Test
    void essayRubricMustSumTo100() {
        assertThat(validate(essay("e1", 60, 30)))
                .anyMatch(m -> m.contains("rubric weights must sum to 100") && m.contains("e1"));
    }

    @Test
    void essayRequiresModelAnswer() {
        QuestionDef noModel = new QuestionDef("e2", "jwt", Level.ADVANCED, QType.ESSAY, "문제", "해설",
                null, null, null, List.of(new RubricItem("p", 100)), " ", "h");
        assertThat(validate(noModel)).anyMatch(m -> m.contains("model answer") && m.contains("e2"));
    }

    @Test
    void correctChoiceMustExist() {
        assertThat(validate(choice("c1", "z")))
                .anyMatch(m -> m.contains("correct choice not found") && m.contains("c1"));
    }

    @Test
    void shortRequiresAcceptedAnswers() {
        assertThat(validate(shortQ("s1", List.of())))
                .anyMatch(m -> m.contains("accepted answers") && m.contains("s1"));
        assertThat(validate(shortQ("s2", null)))
                .anyMatch(m -> m.contains("accepted answers") && m.contains("s2"));
    }

    @Test
    void unknownKeywordIsReported() {
        QuestionDef q = new QuestionDef("c1", "nope", Level.BASIC, QType.CHOICE, "문제", "해설",
                List.of(new Choice("a", "A")), "a", null, null, null, "h");
        assertThat(validate(q)).anyMatch(m -> m.contains("unknown keyword") && m.contains("nope"));
    }

    @Test
    void unknownCategoryOnKeywordIsReported() {
        List<KeywordDef> kws = List.of(new KeywordDef("jwt", "ghost", "JWT", 1, "x"));
        assertThat(validator.validate(new ContentSet(CATS, kws, List.of())))
                .anyMatch(m -> m.contains("unknown category") && m.contains("ghost"));
    }
}
