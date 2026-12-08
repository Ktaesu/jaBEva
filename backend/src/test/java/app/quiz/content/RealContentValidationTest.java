package app.quiz.content;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import org.junit.jupiter.api.Test;

/** Guards the real content/ directory of the repository: the build fails if content is malformed. */
class RealContentValidationTest {

    static Path contentRoot() {
        String override = System.getProperty("content.root", System.getenv("CONTENT_ROOT"));
        Path root = override != null && !override.isBlank()
                ? Paths.get(override)
                : Paths.get("").toAbsolutePath().resolve("../content").normalize();
        if (!Files.isDirectory(root)) {
            throw new IllegalStateException("content root not found: " + root
                    + " (set -Dcontent.root or CONTENT_ROOT)");
        }
        return root;
    }

    @Test
    void realContentParsesAndValidates() {
        ContentModel.ContentSet set = new ContentParser().parse(contentRoot());

        assertThat(set.questions()).isNotEmpty();
        assertThat(new ContentValidator().validate(set)).isEmpty();
    }
}
