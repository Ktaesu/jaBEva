package app.quiz.content;

import app.quiz.content.ContentModel.CategoryDef;
import app.quiz.content.ContentModel.ContentSet;
import app.quiz.content.ContentModel.KeywordDef;
import app.quiz.content.ContentModel.QuestionDef;
import app.quiz.domain.Category;
import app.quiz.domain.CategoryRepository;
import app.quiz.domain.Keyword;
import app.quiz.domain.KeywordRepository;
import app.quiz.domain.Question;
import app.quiz.domain.QuestionRepository;
import app.quiz.domain.QuestionStat;
import app.quiz.domain.QuestionStatRepository;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Idempotently syncs a {@link ContentSet} into the database, detecting changes by content hash. */
@Service
public class ContentSeeder {

    public record SeedResult(int inserted, int updated, int unchanged, int deactivated) {
    }

    private final CategoryRepository categories;
    private final KeywordRepository keywords;
    private final QuestionRepository questions;
    private final QuestionStatRepository stats;

    public ContentSeeder(CategoryRepository categories, KeywordRepository keywords,
                         QuestionRepository questions, QuestionStatRepository stats) {
        this.categories = categories;
        this.keywords = keywords;
        this.questions = questions;
        this.stats = stats;
    }

    @Transactional
    public SeedResult seed(ContentSet set) {
        upsertCategories(set);
        upsertKeywords(set);

        Map<String, Question> existing = questions.findAll().stream()
                .collect(Collectors.toMap(Question::getId, q -> q));
        Set<String> statIds = stats.findAll().stream().map(QuestionStat::getQuestionId)
                .collect(Collectors.toCollection(HashSet::new));
        Set<String> incoming = new HashSet<>();

        int inserted = 0;
        int updated = 0;
        int unchanged = 0;
        for (QuestionDef def : set.questions()) {
            incoming.add(def.id());
            Question q = existing.get(def.id());
            if (q == null) {
                q = new Question(def.id());
                apply(q, def);
                questions.save(q);
                inserted++;
            } else if (q.isActive() && q.getContentHash().equals(def.contentHash())) {
                unchanged++;
            } else {
                apply(q, def);
                updated++;
            }
            if (statIds.add(def.id())) {
                stats.save(new QuestionStat(def.id()));
            }
        }

        int deactivated = 0;
        for (Question q : existing.values()) {
            if (q.isActive() && !incoming.contains(q.getId())) {
                q.setActive(false);
                deactivated++;
            }
        }
        questions.flush();
        return new SeedResult(inserted, updated, unchanged, deactivated);
    }

    private void upsertCategories(ContentSet set) {
        Map<String, Category> existing = categories.findAll().stream()
                .collect(Collectors.toMap(Category::getId, c -> c));
        for (CategoryDef def : set.categories()) {
            Category c = existing.get(def.id());
            if (c == null) {
                categories.save(new Category(def.id(), def.name(), def.order()));
            } else {
                c.setName(def.name());
                c.setSortOrder(def.order());
            }
        }
        categories.flush();
    }

    private void upsertKeywords(ContentSet set) {
        Map<String, Keyword> existing = keywords.findAll().stream()
                .collect(Collectors.toMap(Keyword::getId, k -> k));
        for (KeywordDef def : set.keywords()) {
            Keyword k = existing.get(def.id());
            if (k == null) {
                keywords.save(new Keyword(def.id(), def.categoryId(), def.name(), def.conceptMd(), def.order()));
            } else {
                k.setCategoryId(def.categoryId());
                k.setName(def.name());
                k.setConceptMd(def.conceptMd());
                k.setSortOrder(def.order());
            }
        }
        keywords.flush();
    }

    private static void apply(Question q, QuestionDef def) {
        q.setKeywordId(def.keywordId());
        q.setLevel(def.level());
        q.setType(def.type());
        q.setBody(def.body());
        q.setExplanation(def.explanation());
        q.setChoices(def.choices());
        q.setCorrectChoice(def.correctChoice());
        q.setAcceptedAnswers(def.acceptedAnswers());
        q.setRubric(def.rubric());
        q.setModelAnswer(def.modelAnswer());
        q.setContentHash(def.contentHash());
        q.setActive(true);
    }
}
