package app.quiz.content;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Parses, validates and seeds content on startup; any validation error aborts startup. */
@Component
@ConditionalOnProperty(name = "content.seed-on-startup", havingValue = "true", matchIfMissing = true)
public class ContentSeedRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ContentSeedRunner.class);

    private final ContentSeeder seeder;
    private final Path root;

    public ContentSeedRunner(ContentSeeder seeder, @Value("${content.root:../content}") String root) {
        this.seeder = seeder;
        this.root = Path.of(root);
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!Files.isDirectory(root)) {
            throw new IllegalStateException("content root not found: " + root.toAbsolutePath());
        }
        ContentModel.ContentSet set = new ContentParser().parse(root);
        List<String> errors = new ContentValidator().validate(set);
        if (!errors.isEmpty()) {
            throw new IllegalStateException("content validation failed:\n" + String.join("\n", errors));
        }
        log.info("content seeded: {}", seeder.seed(set));
    }
}
