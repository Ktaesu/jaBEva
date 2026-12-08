package app.quiz.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import app.quiz.content.ContentModel.ContentSet;
import app.quiz.content.ContentParser;
import app.quiz.content.ContentSeeder;
import app.quiz.support.PostgresTestBase;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
class CatalogApiTest extends PostgresTestBase {

    @Autowired
    MockMvc mvc;

    @Autowired
    ContentSeeder seeder;

    @Autowired
    JdbcTemplate jdbc;

    private ContentSet sample;

    @BeforeEach
    void setUp() throws Exception {
        jdbc.execute("TRUNCATE question_stat, question, keyword, category CASCADE");
        sample = new ContentParser().parse(Paths.get(getClass().getResource("/content-fixture").toURI()));
        seeder.seed(sample);
    }

    @Test
    void categoriesContainJwtKeyword() throws Exception {
        mvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").isNotEmpty())
                .andExpect(jsonPath("$[0].name").isNotEmpty())
                .andExpect(jsonPath("$[0].keywords[?(@.id=='jwt')]").isNotEmpty())
                .andExpect(jsonPath("$[0].keywords[0].name").isNotEmpty());
    }

    @Test
    void keywordDetailHasConceptAndActiveCounts() throws Exception {
        mvc.perform(get("/api/keywords/jwt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("jwt"))
                .andExpect(jsonPath("$.categoryId").isNotEmpty())
                .andExpect(jsonPath("$.conceptMd").isNotEmpty())
                .andExpect(jsonPath("$.counts.BASIC").value(1))
                .andExpect(jsonPath("$.counts.INTERMEDIATE").value(1))
                .andExpect(jsonPath("$.counts.ADVANCED").value(1));
    }

    @Test
    void keywordCountsExcludeInactive() throws Exception {
        deactivateBasicQuestion();

        mvc.perform(get("/api/keywords/jwt"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.counts.BASIC").value(0))
                .andExpect(jsonPath("$.counts.INTERMEDIATE").value(1));
    }

    @Test
    void unknownKeywordIs404() throws Exception {
        mvc.perform(get("/api/keywords/nope"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("not_found"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void questionListHidesAnswerFields() throws Exception {
        String json = mvc.perform(get("/api/keywords/jwt/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andReturn().getResponse().getContentAsString();

        for (String forbidden : List.of("correct", "explanation", "acceptedAnswers", "rubric", "modelAnswer")) {
            assertThat(json).as("key %s", forbidden).doesNotContain("\"" + forbidden);
        }
    }

    @Test
    void questionListShapeAndLevelFilter() throws Exception {
        mvc.perform(get("/api/keywords/jwt/questions").param("level", "BASIC"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("jwt-basic-001"))
                .andExpect(jsonPath("$[0].level").value("BASIC"))
                .andExpect(jsonPath("$[0].type").value("CHOICE"))
                .andExpect(jsonPath("$[0].body").isNotEmpty())
                .andExpect(jsonPath("$[0].choices.length()").value(4))
                .andExpect(jsonPath("$[0].choices[0].id").isNotEmpty())
                .andExpect(jsonPath("$[0].choices[0].text").isNotEmpty());

        mvc.perform(get("/api/keywords/jwt/questions").param("level", "INTERMEDIATE"))
                .andExpect(jsonPath("$[0].type").value("SHORT"))
                .andExpect(jsonPath("$[0].choices").value((Object) null));
    }

    @Test
    void questionListExcludesInactive() throws Exception {
        deactivateBasicQuestion();

        mvc.perform(get("/api/keywords/jwt/questions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.id=='jwt-basic-001')]").isEmpty());
    }

    @Test
    void questionListForUnknownKeywordIs404() throws Exception {
        mvc.perform(get("/api/keywords/nope/questions"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("not_found"));
    }

    @Test
    void invalidLevelIs400() throws Exception {
        mvc.perform(get("/api/keywords/jwt/questions").param("level", "EXPERT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bad_request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void batchKeepsRequestOrderAndSkipsInactiveAndUnknown() throws Exception {
        deactivateBasicQuestion();

        String json = mvc.perform(post("/api/questions/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"ids\":[\"jwt-adv-001\",\"ghost-1\",\"jwt-basic-001\",\"jwt-inter-001\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("jwt-adv-001"))
                .andExpect(jsonPath("$[0].type").value("ESSAY"))
                .andExpect(jsonPath("$[1].id").value("jwt-inter-001"))
                .andReturn().getResponse().getContentAsString();

        for (String forbidden : List.of("correct", "explanation", "acceptedAnswers", "rubric", "modelAnswer")) {
            assertThat(json).doesNotContain("\"" + forbidden);
        }
    }

    @Test
    void batchOfExactly100IdsIsAccepted() throws Exception {
        mvc.perform(post("/api/questions/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(idsBody(100)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void batchOf101IdsIs400() throws Exception {
        mvc.perform(post("/api/questions/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(idsBody(101)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bad_request"))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void batchRejectsMissingEmptyOrMalformedBody() throws Exception {
        mvc.perform(post("/api/questions/batch").contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bad_request"));
        mvc.perform(post("/api/questions/batch").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bad_request"));
        mvc.perform(post("/api/questions/batch").contentType(MediaType.APPLICATION_JSON).content("{\"ids\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bad_request"));
        mvc.perform(post("/api/questions/batch").contentType(MediaType.APPLICATION_JSON).content("{not json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("bad_request"));
    }

    /** Reseed without jwt-basic-001 so it becomes inactive. */
    private void deactivateBasicQuestion() {
        var rest = sample.questions().stream().filter(q -> !q.id().equals("jwt-basic-001")).toList();
        seeder.seed(new ContentSet(sample.categories(), sample.keywords(), rest));
        assertThat(jdbc.queryForObject("SELECT active FROM question WHERE id = 'jwt-basic-001'", Boolean.class))
                .isFalse();
    }

    private static String idsBody(int n) {
        return IntStream.range(0, n).mapToObj(i -> "\"q-" + i + "\"")
                .collect(Collectors.joining(",", "{\"ids\":[", "]}"));
    }
}
