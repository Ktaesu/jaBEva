package app.quiz.grading.ai;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.quiz.content.ContentModel.RubricItem;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class EssayResponseParserTest {

    private final EssayResponseParser parser = new EssayResponseParser();
    private final List<RubricItem> rubric = List.of(new RubricItem("a", 30), new RubricItem("b", 25),
            new RubricItem("c", 25), new RubricItem("d", 20));

    private static String items(String... entries) {
        return "{\"items\":[" + String.join(",", entries) + "]}";
    }

    private static String item(String score, String comment) {
        return "{\"score\":" + score + ",\"comment\":" + comment + "}";
    }

    private void assertInvalid(String raw) {
        assertThatThrownBy(() -> parser.parse(raw, rubric)).isInstanceOf(InvalidGradingException.class);
    }

    @Test
    void parsesValidResponse() {
        String raw = "{\"items\":[{\"score\":30,\"comment\":\"a\"},{\"score\":10,\"comment\":\"b\"},"
                + "{\"score\":0,\"comment\":\"\"},{\"score\":20,\"comment\":\"d\"}]}";

        List<ItemScore> r = parser.parse(raw, rubric);

        assertThat(r).containsExactly(new ItemScore(30, "a"), new ItemScore(10, "b"),
                new ItemScore(0, ""), new ItemScore(20, "d"));
    }

    @Test
    void unknownFieldsAreIgnored() {
        String raw = "{\"extra\":1,\"items\":[{\"score\":1,\"comment\":\"a\",\"x\":true},"
                + item("1", "\"b\"") + "," + item("1", "\"c\"") + "," + item("1", "\"d\"") + "]}";

        assertThat(parser.parse(raw, rubric)).hasSize(4);
    }

    @Test
    void missingCommentBecomesEmpty() {
        String raw = items("{\"score\":1}", item("1", "\"b\""), item("1", "\"c\""), item("1", "\"d\""));

        assertThat(parser.parse(raw, rubric).get(0).comment()).isEmpty();
    }

    @Test
    void scoreOverWeightIsRejected() {
        assertInvalid(items(item("31", "\"a\""), item("0", "\"b\""), item("0", "\"c\""), item("0", "\"d\"")));
    }

    @Test
    void injectedMaxScoresBeyondWeightsAreRejected() {
        assertInvalid(items(item("100", "\"a\""), item("100", "\"b\""), item("100", "\"c\""),
                item("100", "\"d\"")));
    }

    @Test
    void scoreEqualToWeightIsAccepted() {
        String raw = items(item("30", "\"a\""), item("25", "\"b\""), item("25", "\"c\""), item("20", "\"d\""));
        assertThat(parser.parse(raw, rubric)).hasSize(4);
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "12.5", "12.0", "\"10\"", "null", "true", "1e1", "99999999999"})
    void badScoreValuesAreRejected(String score) {
        assertInvalid(items(item(score, "\"a\""), item("0", "\"b\""), item("0", "\"c\""), item("0", "\"d\"")));
    }

    @Test
    void wrongItemCountIsRejected() {
        assertInvalid(items(item("1", "\"a\""), item("1", "\"b\""), item("1", "\"c\"")));
        assertInvalid(items(item("1", "\"a\""), item("1", "\"b\""), item("1", "\"c\""), item("1", "\"d\""),
                item("1", "\"e\"")));
    }

    @Test
    void missingScoreIsRejected() {
        assertInvalid(items("{\"comment\":\"a\"}", item("1", "\"b\""), item("1", "\"c\""), item("1", "\"d\"")));
    }

    @Test
    void missingOrNonArrayItemsIsRejected() {
        assertInvalid("{}");
        assertInvalid("{\"items\":{}}");
        assertInvalid("[]");
        assertInvalid("null");
    }

    @Test
    void itemThatIsNotObjectIsRejected() {
        assertInvalid(items("5", item("1", "\"b\""), item("1", "\"c\""), item("1", "\"d\"")));
    }

    @Test
    void notJsonIsRejected() {
        assertInvalid("죄송합니다, 채점할 수 없습니다.");
    }

    @Test
    void codeFencedJsonIsRejected() {
        assertInvalid("```json\n"
                + items(item("1", "\"a\""), item("1", "\"b\""), item("1", "\"c\""), item("1", "\"d\""))
                + "\n```");
    }

    @Test
    void trailingGarbageIsRejected() {
        assertInvalid(items(item("1", "\"a\""), item("1", "\"b\""), item("1", "\"c\""), item("1", "\"d\""))
                + " 끝");
    }

    @Test
    void emptyAndNullAreRejected() {
        assertInvalid("");
        assertInvalid("  ");
        assertInvalid(null);
    }

    @Test
    void nonStringCommentIsRejected() {
        assertInvalid(items(item("1", "5"), item("1", "\"b\""), item("1", "\"c\""), item("1", "\"d\"")));
        assertInvalid(items(item("1", "{\"x\":1}"), item("1", "\"b\""), item("1", "\"c\""), item("1", "\"d\"")));
    }

    @Test
    void commentIsTrimmedAndCappedAt200Chars() {
        String longComment = "  " + "가".repeat(300) + "  ";
        String raw = items(item("1", "\"" + longComment + "\""), item("1", "\" b \""), item("1", "\"c\""),
                item("1", "\"d\""));

        List<ItemScore> r = parser.parse(raw, rubric);

        assertThat(r.get(0).comment()).hasSize(200).isEqualTo("가".repeat(200));
        assertThat(r.get(1).comment()).isEqualTo("b");
    }
}
