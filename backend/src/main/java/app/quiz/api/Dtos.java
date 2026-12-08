package app.quiz.api;

import app.quiz.content.ContentModel.Level;
import app.quiz.content.ContentModel.QType;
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

    public record ErrorBody(String error, String message) {
    }
}
