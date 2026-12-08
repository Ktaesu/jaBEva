package app.quiz.api;

import app.quiz.api.ApiExceptionHandler.ApiException;
import app.quiz.api.Dtos.CategoryDto;
import app.quiz.api.Dtos.ChoiceDto;
import app.quiz.api.Dtos.KeywordDto;
import app.quiz.api.Dtos.KeywordRef;
import app.quiz.api.Dtos.QuestionDto;
import app.quiz.content.ContentModel.Level;
import app.quiz.domain.CategoryRepository;
import app.quiz.domain.Keyword;
import app.quiz.domain.KeywordRepository;
import app.quiz.domain.Question;
import app.quiz.domain.QuestionRepository;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class CatalogService {

    private final CategoryRepository categories;
    private final KeywordRepository keywords;
    private final QuestionRepository questions;

    public CatalogService(CategoryRepository categories, KeywordRepository keywords, QuestionRepository questions) {
        this.categories = categories;
        this.keywords = keywords;
        this.questions = questions;
    }

    /** Two queries total: all categories and all keywords, joined in memory. */
    public List<CategoryDto> catalog() {
        Map<String, List<KeywordRef>> byCategory = keywords.findAllByOrderBySortOrderAscIdAsc().stream()
                .collect(Collectors.groupingBy(Keyword::getCategoryId, LinkedHashMap::new,
                        Collectors.mapping(k -> new KeywordRef(k.getId(), k.getName()), Collectors.toList())));
        return categories.findAllByOrderBySortOrderAscIdAsc().stream()
                .map(c -> new CategoryDto(c.getId(), c.getName(), byCategory.getOrDefault(c.getId(), List.of())))
                .toList();
    }

    public KeywordDto keyword(String id) {
        Keyword k = requireKeyword(id);
        Map<Level, Integer> counts = new EnumMap<>(Level.class);
        for (Level l : Level.values()) {
            counts.put(l, 0);
        }
        questions.countActiveByLevel(id).forEach(c -> counts.put(c.getLevel(), (int) c.getTotal()));
        return new KeywordDto(k.getId(), k.getName(), k.getCategoryId(), k.getConceptMd(), counts);
    }

    public List<QuestionDto> questionsOf(String keywordId, Level level) {
        requireKeyword(keywordId);
        List<Question> found = level == null
                ? questions.findByKeywordIdAndActiveTrueOrderByIdAsc(keywordId).stream()
                        .sorted(Comparator.comparing(Question::getLevel)) // stable: level order, then id
                        .toList()
                : questions.findByKeywordIdAndLevelAndActiveTrueOrderByIdAsc(keywordId, level);
        return found.stream().map(CatalogService::toDto).toList();
    }

    public List<QuestionDto> batch(List<String> ids) {
        Map<String, Question> byId = questions.findByIdInAndActiveTrue(ids).stream()
                .collect(Collectors.toMap(Question::getId, q -> q));
        return ids.stream().distinct().map(byId::get).filter(Objects::nonNull).map(CatalogService::toDto).toList();
    }

    private Keyword requireKeyword(String id) {
        return keywords.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "not_found", "keyword not found: " + id));
    }

    private static QuestionDto toDto(Question q) {
        List<ChoiceDto> choices = q.getChoices() == null ? null
                : q.getChoices().stream().map(c -> new ChoiceDto(c.id(), c.text())).toList();
        return new QuestionDto(q.getId(), q.getLevel(), q.getType(), q.getBody(), choices);
    }
}
