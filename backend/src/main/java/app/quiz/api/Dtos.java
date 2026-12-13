package app.quiz.api;

import app.quiz.content.ContentModel.Level;
import app.quiz.content.ContentModel.QType;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;
import java.util.Map;

public final class Dtos {

    private Dtos() {
    }

    public record KeywordRef(String id, String name) {
    }

    public record CategoryDto(String id, String name, List<KeywordRef> keywords) {
    }

    public record KeywordDto(String id, String name, String categoryId, String conceptMd, Map<Level, Integer> counts) {
    }

    public record ChoiceDto(String id, String text) {
    }

    public record QuestionDto(String id, Level level, QType type, String body, List<ChoiceDto> choices) {
    }

    public record BatchRequest(List<String> ids) {
    }

    public record AnswerRequest(String choiceId, String text) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AnswerResult(boolean correct, String explanation, String correctChoiceId,
                               List<String> acceptedAnswers) {
    }

    public enum EssayMode { AI, SELF }

    public record EssayRequest(String text, EssayMode mode) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record RubricItemResult(String point, int weight, Integer score, String comment) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record EssayResult(EssayMode mode, String fallbackReason, Integer score, Boolean correct, int passScore,
                              List<RubricItemResult> items, String modelAnswer, String explanation) {
    }

    public record ErrorBody(String error, String message) {
    }
}
