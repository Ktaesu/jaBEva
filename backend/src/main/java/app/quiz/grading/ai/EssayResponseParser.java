package app.quiz.grading.ai;

import app.quiz.content.ContentModel.RubricItem;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** Strictly validates the model's JSON against the rubric. Any deviation throws {@link InvalidGradingException}. */
@Component
public class EssayResponseParser {

    static final int MAX_COMMENT_LENGTH = 200;

    private final JsonMapper mapper = JsonMapper.builder().build();

    public List<ItemScore> parse(String raw, List<RubricItem> rubric) {
        if (raw == null || raw.isBlank()) {
            throw new InvalidGradingException("empty response");
        }
        JsonNode root;
        try {
            root = mapper.readTree(raw);
        } catch (JacksonException e) {
            throw new InvalidGradingException("response is not valid JSON", e);
        }
        JsonNode items = root == null ? null : root.get("items");
        if (items == null || !items.isArray()) {
            throw new InvalidGradingException("missing items array");
        }
        if (items.size() != rubric.size()) {
            throw new InvalidGradingException("item count " + items.size() + " != rubric " + rubric.size());
        }
        List<ItemScore> result = new ArrayList<>(rubric.size());
        for (int i = 0; i < rubric.size(); i++) {
            JsonNode item = items.get(i);
            if (item == null || !item.isObject()) {
                throw new InvalidGradingException("item " + i + " is not an object");
            }
            JsonNode score = item.get("score");
            if (score == null || !score.isIntegralNumber() || !score.canConvertToInt()) {
                throw new InvalidGradingException("item " + i + " score is not an integer");
            }
            int value = score.intValue();
            if (value < 0 || value > rubric.get(i).weight()) {
                throw new InvalidGradingException("item " + i + " score out of range");
            }
            result.add(new ItemScore(value, comment(item.get("comment"), i)));
        }
        return result;
    }

    private static String comment(JsonNode node, int index) {
        if (node == null || node.isNull()) {
            return "";
        }
        if (!node.isString()) {
            throw new InvalidGradingException("item " + index + " comment is not a string");
        }
        String text = node.stringValue().strip();
        return text.length() > MAX_COMMENT_LENGTH ? text.substring(0, MAX_COMMENT_LENGTH) : text;
    }
}
