package app.quiz.content;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import app.quiz.content.ContentModel.*;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ContentParserTest {

    private final ContentParser parser = new ContentParser();

    private Path fixtureRoot() throws URISyntaxException {
        return Paths.get(getClass().getResource("/content-fixture").toURI());
    }

    @Test
    void parsesCategoriesKeywordsAndQuestions() throws Exception {
        ContentSet set = parser.parse(fixtureRoot());

        assertThat(set.categories()).containsExactly(new CategoryDef("auth", "인증/인가", 1));
        assertThat(set.keywords()).hasSize(1);
        KeywordDef jwt = set.keywords().get(0);
        assertThat(jwt.id()).isEqualTo("jwt");
        assertThat(jwt.categoryId()).isEqualTo("auth");
        assertThat(jwt.name()).isEqualTo("JWT");
        assertThat(jwt.conceptMd()).isEqualTo("JWT 개념 요약.");
        assertThat(set.questions()).extracting(QuestionDef::id)
                .containsExactlyInAnyOrder("jwt-basic-001", "jwt-inter-001", "jwt-adv-001");
    }

    @Test
    void parsesChoiceQuestion() throws Exception {
        QuestionDef q = find("jwt-basic-001");

        assertThat(q.level()).isEqualTo(Level.BASIC);
        assertThat(q.type()).isEqualTo(QType.CHOICE);
        assertThat(q.keywordId()).isEqualTo("jwt");
        assertThat(q.choices()).hasSize(4);
        assertThat(q.choices()).extracting(Choice::id).contains(q.correctChoice());
        assertThat(q.body()).isEqualTo("JWT 구조는?");
        assertThat(q.explanation()).isEqualTo("Header.Payload.Signature 이다.");
        assertThat(q.contentHash()).hasSize(64).matches("[0-9a-f]{64}");
    }

    @Test
    void parsesShortQuestion() throws Exception {
        QuestionDef q = find("jwt-inter-001");

        assertThat(q.type()).isEqualTo(QType.SHORT);
        assertThat(q.level()).isEqualTo(Level.INTERMEDIATE);
        assertThat(q.acceptedAnswers()).containsExactly("HS256");
    }

    @Test
    void parsesEssayQuestion() throws Exception {
        QuestionDef q = find("jwt-adv-001");

        assertThat(q.type()).isEqualTo(QType.ESSAY);
        assertThat(q.rubric()).containsExactly(new RubricItem("분리 이유", 60), new RubricItem("회전", 40));
        assertThat(q.modelAnswer()).isEqualTo("모범답안 본문.");
    }

    @Test
    void crlfAndBomFilesParseAndHashSameAsLf(@TempDir Path dir) throws Exception {
        copyDir(fixtureRoot(), dir);
        Path file = dir.resolve("questions/auth/jwt/jwt-inter-001.md");
        String lf = Files.readString(file).replace("\r\n", "\n");
        QuestionDef original = find("jwt-inter-001");

        Files.writeString(file, lf.replace("\n", "\r\n"));
        QuestionDef crlf = parseQuestion(dir, "jwt-inter-001");
        Files.writeString(file, "﻿" + lf);
        QuestionDef bom = parseQuestion(dir, "jwt-inter-001");

        for (QuestionDef variant : new QuestionDef[] {crlf, bom}) {
            assertThat(variant.body()).isEqualTo(original.body());
            assertThat(variant.explanation()).isEqualTo(original.explanation());
            assertThat(variant.acceptedAnswers()).isEqualTo(original.acceptedAnswers());
            assertThat(variant.contentHash()).isEqualTo(original.contentHash());
        }
    }

    @Test
    void contentChangeChangesHash(@TempDir Path dir) throws Exception {
        copyDir(fixtureRoot(), dir);
        Path file = dir.resolve("questions/auth/jwt/jwt-inter-001.md");
        Files.writeString(file, Files.readString(file).replace("HS256.", "HS384."));

        assertThat(parseQuestion(dir, "jwt-inter-001").contentHash())
                .isNotEqualTo(find("jwt-inter-001").contentHash());
    }

    private QuestionDef parseQuestion(Path root, String id) {
        return parser.parse(root).questions().stream()
                .filter(q -> q.id().equals(id)).findFirst().orElseThrow();
    }

    @Test
    void unquotedBooleanInAcceptedFails(@TempDir Path dir) throws Exception {
        copyDir(fixtureRoot(), dir);
        Path file = dir.resolve("questions/auth/jwt/jwt-inter-001.md");
        Files.writeString(file, Files.readString(file).replace("  - HS256", "  - no"));

        assertThatThrownBy(() -> parser.parse(dir))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("jwt-inter-001")
                .hasMessageContaining("accepted")
                .hasMessageContaining("문자열이 아닙니다");
    }

    @Test
    void unquotedNumberInAcceptedFails(@TempDir Path dir) throws Exception {
        copyDir(fixtureRoot(), dir);
        Path file = dir.resolve("questions/auth/jwt/jwt-inter-001.md");
        Files.writeString(file, Files.readString(file).replace("  - HS256", "  - 1.10"));

        assertThatThrownBy(() -> parser.parse(dir))
                .hasMessageContaining("jwt-inter-001")
                .hasMessageContaining("Double");
    }

    @Test
    void unquotedBooleanChoiceTextFails(@TempDir Path dir) throws Exception {
        copyDir(fixtureRoot(), dir);
        Path file = dir.resolve("questions/auth/jwt/jwt-basic-001.md");
        Files.writeString(file, Files.readString(file).replace("text: Header.Body.Footer", "text: off"));

        assertThatThrownBy(() -> parser.parse(dir))
                .hasMessageContaining("jwt-basic-001")
                .hasMessageContaining("선택지 text");
    }

    @Test
    void missingQuestionSectionFails(@TempDir Path dir) throws Exception {
        copyDir(fixtureRoot(), dir);
        Path file = dir.resolve("questions/auth/jwt/jwt-inter-001.md");
        Files.writeString(file, Files.readString(file).replace("# 문제", "# 질문"));

        assertThatThrownBy(() -> parser.parse(dir))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("jwt-inter-001.md")
                .hasMessageContaining("# 문제");
    }

    @Test
    void missingFrontMatterFails(@TempDir Path dir) throws Exception {
        copyDir(fixtureRoot(), dir);
        Files.writeString(dir.resolve("keywords/auth/jwt.md"), "no front matter");

        assertThatThrownBy(() -> parser.parse(dir))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("front matter");
    }

    private QuestionDef find(String id) throws Exception {
        return parser.parse(fixtureRoot()).questions().stream()
                .filter(q -> q.id().equals(id)).findFirst().orElseThrow();
    }

    private static void copyDir(Path from, Path to) throws IOException {
        try (var stream = Files.walk(from)) {
            for (Path p : (Iterable<Path>) stream::iterator) {
                Path target = to.resolve(from.relativize(p).toString());
                if (Files.isDirectory(p)) {
                    Files.createDirectories(target);
                } else {
                    Files.copy(p, target);
                }
            }
        }
    }
}
