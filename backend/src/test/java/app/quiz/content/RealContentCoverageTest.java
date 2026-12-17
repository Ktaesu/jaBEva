package app.quiz.content;

import static org.assertj.core.api.Assertions.assertThat;

import app.quiz.content.ContentModel.ContentSet;
import app.quiz.content.ContentModel.KeywordDef;
import app.quiz.content.ContentModel.Level;
import app.quiz.content.ContentModel.QType;
import app.quiz.content.ContentModel.QuestionDef;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/** Quality guards for the real content/ directory (M3 spec 5.1): counts, summaries, choices, rubrics, file layout. */
class RealContentCoverageTest {

    private static Path root;
    private static ContentSet set;

    @BeforeAll
    static void load() {
        root = RealContentValidationTest.contentRoot();
        set = new ContentParser().parse(root);
    }

    private List<QuestionDef> questionsOf(KeywordDef keyword, Level level) {
        return set.questions().stream()
                .filter(q -> q.keywordId().equals(keyword.id()) && q.level() == level)
                .toList();
    }

    @Test
    void everyKeywordHasFiveThreeTwoQuestions() {
        for (KeywordDef k : set.keywords()) {
            assertCountAndType(k, Level.BASIC, 5, QType.CHOICE);
            assertCountAndType(k, Level.INTERMEDIATE, 3, QType.SHORT);
            assertCountAndType(k, Level.ADVANCED, 2, QType.ESSAY);
        }
    }

    private void assertCountAndType(KeywordDef k, Level level, int count, QType type) {
        List<QuestionDef> qs = questionsOf(k, level);
        assertThat(qs).as("%s %s question count", k.id(), level).hasSize(count);
        assertThat(qs).as("%s %s question type", k.id(), level).allMatch(q -> q.type() == type);
    }

    @Test
    void everyKeywordHasConceptSummaryOfReasonableLength() {
        for (KeywordDef k : set.keywords()) {
            assertThat(k.conceptMd()).as("concept summary of %s", k.id()).isNotNull();
            assertThat(k.conceptMd().length()).as("concept summary length of %s", k.id())
                    .isBetween(400, 1000);
        }
    }

    @Test
    void correctChoicePositionVariesWithinKeyword() {
        for (KeywordDef k : set.keywords()) {
            Set<String> positions = questionsOf(k, Level.BASIC).stream()
                    .map(QuestionDef::correctChoice)
                    .collect(Collectors.toSet());
            assertThat(positions).as("distinct correct choice ids in %s", k.id()).hasSizeGreaterThanOrEqualTo(2);
        }
    }

    @Test
    void essayRubricsAreGranular() {
        for (QuestionDef q : set.questions()) {
            if (q.type() != QType.ESSAY) {
                continue;
            }
            assertThat(q.rubric()).as("rubric items of %s", q.id()).hasSizeBetween(3, 5);
            assertThat(q.rubric()).as("rubric weights of %s", q.id()).allMatch(r -> r.weight() <= 40);
        }
    }

    @Test
    void questionFilesMatchIdAndKeywordFolder() throws IOException {
        Path questionsDir = root.resolve("questions");
        try (Stream<Path> files = Files.walk(questionsDir)) {
            List<Path> all = files.filter(Files::isRegularFile).toList();
            for (QuestionDef q : set.questions()) {
                assertThat(all).as("file of %s", q.id()).anyMatch(p ->
                        p.getFileName().toString().equals(q.id() + ".md")
                                && p.getParent().getFileName().toString().equals(q.keywordId()));
            }
        }
    }
}
