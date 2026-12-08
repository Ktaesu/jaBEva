package app.quiz.content;

import app.quiz.content.ContentModel.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

/** Checks cross-file consistency of a parsed {@link ContentSet}. Returns error messages; empty means valid. */
public class ContentValidator {

    public List<String> validate(ContentSet set) {
        List<String> errors = new ArrayList<>();

        Set<String> categoryIds = checkUnique("category", set.categories(), CategoryDef::id, errors);
        Set<String> keywordIds = checkUnique("keyword", set.keywords(), KeywordDef::id, errors);
        checkUnique("question", set.questions(), QuestionDef::id, errors);

        for (KeywordDef k : set.keywords()) {
            if (!categoryIds.contains(k.categoryId())) {
                errors.add("keyword " + k.id() + ": unknown category " + k.categoryId());
            }
        }
        for (QuestionDef q : set.questions()) {
            validateQuestion(q, keywordIds, errors);
        }
        return errors;
    }

    private void validateQuestion(QuestionDef q, Set<String> keywordIds, List<String> errors) {
        String prefix = "question " + q.id() + ": ";
        if (!keywordIds.contains(q.keywordId())) {
            errors.add(prefix + "unknown keyword " + q.keywordId());
        }
        if (isBlank(q.body())) {
            errors.add(prefix + "empty question body");
        }
        if (isBlank(q.explanation())) {
            errors.add(prefix + "empty explanation");
        }
        switch (q.type()) {
            case CHOICE -> {
                List<Choice> choices = q.choices() == null ? List.of() : q.choices();
                if (choices.size() < 2) {
                    errors.add(prefix + "choice question needs at least 2 choices");
                }
                Set<String> ids = new HashSet<>();
                for (Choice c : choices) {
                    if (!ids.add(c.id())) {
                        errors.add(prefix + "duplicate choice id " + c.id());
                    }
                }
                if (q.correctChoice() == null || !ids.contains(q.correctChoice())) {
                    errors.add(prefix + "correct choice not found: " + q.correctChoice());
                }
            }
            case SHORT -> {
                if (q.acceptedAnswers() == null || q.acceptedAnswers().isEmpty()
                        || q.acceptedAnswers().stream().anyMatch(ContentValidator::isBlank)) {
                    errors.add(prefix + "short question needs non-empty accepted answers");
                }
            }
            case ESSAY -> {
                List<RubricItem> rubric = q.rubric() == null ? List.of() : q.rubric();
                int sum = rubric.stream().mapToInt(RubricItem::weight).sum();
                if (rubric.isEmpty() || sum != 100) {
                    errors.add(prefix + "rubric weights must sum to 100 (was " + sum + ")");
                }
                if (rubric.stream().anyMatch(r -> r.weight() <= 0 || isBlank(r.point()))) {
                    errors.add(prefix + "rubric items need a point and a positive weight");
                }
                if (isBlank(q.modelAnswer())) {
                    errors.add(prefix + "essay question needs a model answer");
                }
            }
        }
    }

    private static <T> Set<String> checkUnique(String kind, List<T> items, Function<T, String> id,
            List<String> errors) {
        Set<String> seen = new HashSet<>();
        for (T item : items) {
            String value = id.apply(item);
            if (!seen.add(value)) {
                errors.add("duplicate id in " + kind + "s: " + value);
            }
        }
        return seen;
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
