package app.quiz.content;

import java.util.List;

public final class ContentModel {

    private ContentModel() {
    }

    public record CategoryDef(String id, String name, int order) {
    }

    public record KeywordDef(String id, String categoryId, String name, int order, String conceptMd) {
    }

    public record Choice(String id, String text) {
    }

    public record RubricItem(String point, int weight) {
    }

    public enum Level { BASIC, INTERMEDIATE, ADVANCED }

    public enum QType { CHOICE, SHORT, ESSAY }

    public record QuestionDef(
            String id,
            String keywordId,
            Level level,
            QType type,
            String body,
            String explanation,
            List<Choice> choices,
            String correctChoice,
            List<String> acceptedAnswers,
            List<RubricItem> rubric,
            String modelAnswer,
            String contentHash) {
    }

    public record ContentSet(
            List<CategoryDef> categories,
            List<KeywordDef> keywords,
            List<QuestionDef> questions) {
    }
}
