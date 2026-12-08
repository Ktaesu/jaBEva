package app.quiz.content;

import static org.assertj.core.api.Assertions.assertThat;

import app.quiz.content.ContentModel.ContentSet;
import app.quiz.content.ContentModel.QuestionDef;
import app.quiz.content.ContentSeeder.SeedResult;
import app.quiz.support.PostgresTestBase;
import java.net.URISyntaxException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

class ContentSeederTest extends PostgresTestBase {

    @Autowired
    ContentSeeder seeder;

    @Autowired
    JdbcTemplate jdbc;

    private ContentSet sample;

    @BeforeEach
    void setUp() throws URISyntaxException {
        jdbc.execute("TRUNCATE question_stat, question, keyword, category CASCADE");
        sample = new ContentParser().parse(Paths.get(getClass().getResource("/content-fixture").toURI()));
    }

    @Test
    void firstSeedInsertsEverything() {
        SeedResult r = seeder.seed(sample);

        assertThat(r).isEqualTo(new SeedResult(3, 0, 0, 0));
        assertThat(count("category")).isEqualTo(1);
        assertThat(count("keyword")).isEqualTo(1);
        assertThat(count("question")).isEqualTo(3);
        assertThat(count("question_stat")).isEqualTo(3);
        assertThat(jdbc.queryForObject(
                "SELECT jsonb_array_length(choices) FROM question WHERE id = 'jwt-basic-001'", Integer.class))
                .isEqualTo(4);
        assertThat(jdbc.queryForObject(
                "SELECT accepted_answers ->> 0 FROM question WHERE id = 'jwt-inter-001'", String.class))
                .isEqualTo("HS256");
        assertThat(jdbc.queryForObject(
                "SELECT rubric -> 0 ->> 'point' FROM question WHERE id = 'jwt-adv-001'", String.class))
                .isEqualTo("분리 이유");
    }

    @Test
    void reseedingSameSetIsUnchanged() {
        seeder.seed(sample);
        jdbc.update("UPDATE question_stat SET attempts = 5, corrects = 2 WHERE question_id = 'jwt-basic-001'");

        SeedResult r = seeder.seed(sample);

        assertThat(r).isEqualTo(new SeedResult(0, 0, 3, 0));
        assertThat(jdbc.queryForObject(
                "SELECT attempts FROM question_stat WHERE question_id = 'jwt-basic-001'", Long.class)).isEqualTo(5L);
    }

    @Test
    void changedExplanationIsUpdated() {
        seeder.seed(sample);
        List<QuestionDef> changed = new ArrayList<>(sample.questions());
        QuestionDef old = changed.get(0);
        changed.set(0, withExplanation(old, "수정된 해설", "changed-hash"));

        SeedResult r = seeder.seed(new ContentSet(sample.categories(), sample.keywords(), changed));

        assertThat(r).isEqualTo(new SeedResult(0, 1, 2, 0));
        assertThat(jdbc.queryForObject("SELECT explanation FROM question WHERE id = ?", String.class, old.id()))
                .isEqualTo("수정된 해설");
    }

    @Test
    void removedQuestionIsDeactivatedAndReappearingIsReactivated() {
        seeder.seed(sample);
        QuestionDef removed = sample.questions().get(0);
        List<QuestionDef> rest = sample.questions().subList(1, sample.questions().size());

        SeedResult r = seeder.seed(new ContentSet(sample.categories(), sample.keywords(), rest));

        assertThat(r).isEqualTo(new SeedResult(0, 0, 2, 1));
        assertThat(active(removed.id())).isFalse();
        assertThat(seeder.seed(new ContentSet(sample.categories(), sample.keywords(), rest)))
                .isEqualTo(new SeedResult(0, 0, 2, 0));

        SeedResult back = seeder.seed(sample);

        assertThat(back).isEqualTo(new SeedResult(0, 1, 2, 0));
        assertThat(active(removed.id())).isTrue();
    }

    @Test
    void startupRunnerParsesValidatesAndSeeds() throws Exception {
        String root = Paths.get(getClass().getResource("/content-fixture").toURI()).toString();

        new ContentSeedRunner(seeder, root).run(null);

        assertThat(count("question")).isEqualTo(3);
    }

    @Test
    void startupRunnerFailsOnMissingContentRoot() {
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> new ContentSeedRunner(seeder, "no/such/dir").run(null))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("content root not found");
    }

    private int count(String table) {
        return jdbc.queryForObject("SELECT count(*) FROM " + table, Integer.class);
    }

    private boolean active(String id) {
        return jdbc.queryForObject("SELECT active FROM question WHERE id = ?", Boolean.class, id);
    }

    private static QuestionDef withExplanation(QuestionDef q, String explanation, String hash) {
        return new QuestionDef(q.id(), q.keywordId(), q.level(), q.type(), q.body(), explanation, q.choices(),
                q.correctChoice(), q.acceptedAnswers(), q.rubric(), q.modelAnswer(), hash);
    }
}
