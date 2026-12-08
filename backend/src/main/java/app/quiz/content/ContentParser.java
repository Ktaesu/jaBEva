package app.quiz.content;

import app.quiz.content.ContentModel.*;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;
import org.yaml.snakeyaml.Yaml;

/** Parses the content/ directory (categories.yml, keywords/**, questions/**) into a {@link ContentSet}. */
public class ContentParser {

    private static final String H_QUESTION = "# 문제";
    private static final String H_EXPLANATION = "# 해설";
    private static final String H_MODEL_ANSWER = "# 모범답안";

    public ContentSet parse(Path root) {
        return new ContentSet(
                parseCategories(root.resolve("categories.yml")),
                parseKeywords(root.resolve("keywords")),
                parseQuestions(root.resolve("questions")));
    }

    private List<CategoryDef> parseCategories(Path file) {
        Map<String, Object> doc = asMap(new Yaml().load(readNormalized(file)), file);
        List<CategoryDef> result = new ArrayList<>();
        for (Object item : list(doc.get("categories"))) {
            Map<String, Object> m = asMap(item, file);
            result.add(new CategoryDef(str(m, "id", file), str(m, "name", file), integer(m, "order", file)));
        }
        return result;
    }

    private List<KeywordDef> parseKeywords(Path dir) {
        List<KeywordDef> result = new ArrayList<>();
        for (Path file : markdownFiles(dir)) {
            Document doc = split(file);
            Map<String, Object> fm = doc.frontMatter();
            result.add(new KeywordDef(str(fm, "id", file), str(fm, "category", file), str(fm, "name", file),
                    integer(fm, "order", file), doc.rest().strip()));
        }
        return result;
    }

    private List<QuestionDef> parseQuestions(Path dir) {
        List<QuestionDef> result = new ArrayList<>();
        for (Path file : markdownFiles(dir)) {
            result.add(parseQuestion(file));
        }
        return result;
    }

    private QuestionDef parseQuestion(Path file) {
        Document doc = split(file);
        Map<String, Object> fm = doc.frontMatter();
        QType type = enumValue(QType.class, str(fm, "type", file), file);
        Level level = enumValue(Level.class, str(fm, "level", file), file);

        Map<String, String> sections = sections(doc.rest(), file);
        String body = required(sections, H_QUESTION, file);
        String explanation = required(sections, H_EXPLANATION, file);
        String modelAnswer = type == QType.ESSAY ? required(sections, H_MODEL_ANSWER, file) : null;

        List<Choice> choices = null;
        String correct = null;
        List<String> accepted = null;
        List<RubricItem> rubric = null;

        switch (type) {
            case CHOICE -> {
                choices = new ArrayList<>();
                for (Object c : list(fm.get("choices"))) {
                    Map<String, Object> cm = asMap(c, file);
                    choices.add(new Choice(str(cm, "id", file), stringScalar(cm.get("text"), "선택지 text", fm, file)));
                }
                correct = str(fm, "correct", file);
            }
            case SHORT -> {
                accepted = new ArrayList<>();
                for (Object a : list(fm.get("accepted"))) {
                    accepted.add(stringScalar(a, "accepted 항목", fm, file));
                }
            }
            case ESSAY -> {
                rubric = new ArrayList<>();
                for (Object r : list(fm.get("rubric"))) {
                    Map<String, Object> rm = asMap(r, file);
                    rubric.add(new RubricItem(str(rm, "point", file), integer(rm, "weight", file)));
                }
            }
        }

        return new QuestionDef(str(fm, "id", file), str(fm, "keyword", file), level, type, body, explanation,
                choices, correct, accepted, rubric, modelAnswer, sha256(file));
    }

    // ---- front matter and sections ----

    private record Document(Map<String, Object> frontMatter, String rest) {
    }

    private Document split(Path file) {
        String text = readNormalized(file);
        if (!text.startsWith("---\n")) {
            throw fail(file, "missing front matter (file must start with '---')");
        }
        int end = text.indexOf("\n---\n", 3);
        if (end < 0) {
            if (text.endsWith("\n---")) {
                end = text.length() - 4;
            } else {
                throw fail(file, "unterminated front matter (closing '---' not found)");
            }
        }
        String yaml = text.substring(4, end + 1);
        String rest = text.substring(Math.min(text.length(), end + 5));
        return new Document(asMap(new Yaml().load(yaml), file), rest);
    }

    private Map<String, String> sections(String text, Path file) {
        Map<String, String> result = new java.util.LinkedHashMap<>();
        String current = null;
        StringBuilder buf = new StringBuilder();
        for (String line : text.split("\n", -1)) {
            String trimmed = line.stripTrailing();
            if (trimmed.equals(H_QUESTION) || trimmed.equals(H_EXPLANATION) || trimmed.equals(H_MODEL_ANSWER)) {
                if (current != null) {
                    result.put(current, buf.toString().strip());
                }
                if (result.containsKey(trimmed)) {
                    throw fail(file, "duplicate section '" + trimmed + "'");
                }
                current = trimmed;
                buf.setLength(0);
            } else if (current != null) {
                buf.append(line).append('\n');
            }
        }
        if (current != null) {
            result.put(current, buf.toString().strip());
        }
        return result;
    }

    private String required(Map<String, String> sections, String heading, Path file) {
        String value = sections.get(heading);
        if (value == null) {
            throw fail(file, "missing section '" + heading + "'");
        }
        return value;
    }

    // ---- helpers ----

    private List<Path> markdownFiles(Path dir) {
        if (!Files.isDirectory(dir)) {
            throw new IllegalArgumentException("content directory not found: " + dir);
        }
        try (Stream<Path> s = Files.walk(dir)) {
            return s.filter(p -> Files.isRegularFile(p) && p.getFileName().toString().endsWith(".md"))
                    .sorted()
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String readNormalized(Path file) {
        try {
            String text = Files.readString(file, StandardCharsets.UTF_8).replace("\r\n", "\n").replace('\r', '\n');
            return text.startsWith("﻿") ? text.substring(1) : text;
        } catch (IOException e) {
            throw new UncheckedIOException("cannot read " + file, e);
        }
    }

    private String sha256(Path file) {
        // Hash the normalized text (LF newlines, no BOM) so the hash is stable across platforms/checkouts.
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(readNormalized(file).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> asMap(Object o, Path file) {
        if (o instanceof Map<?, ?> m) {
            return (Map<String, Object>) m;
        }
        throw fail(file, "expected a YAML mapping but found: " + o);
    }

    private List<?> list(Object o) {
        return o instanceof List<?> l ? l : List.of();
    }

    private String str(Map<String, Object> m, String key, Path file) {
        Object v = m.get(key);
        if (v == null || String.valueOf(v).isBlank()) {
            throw fail(file, "missing field '" + key + "'");
        }
        return String.valueOf(v);
    }

    /** Rejects scalars YAML 1.1 coerced to boolean/number/null/date (e.g. unquoted `no` -> false). */
    private String stringScalar(Object v, String what, Map<String, Object> fm, Path file) {
        if (v instanceof String s && !s.isBlank()) {
            return s;
        }
        throw fail(file, "문제 '" + fm.get("id") + "'의 " + what + " 값이 문자열이 아닙니다(" + describe(v)
                + "). YAML이 따옴표 없는 값을 다른 타입으로 해석했을 수 있으니 큰따옴표로 감싸세요.");
    }

    private static String describe(Object v) {
        return v == null ? "null/빈 값" : v.getClass().getSimpleName() + ": " + v;
    }

    private int integer(Map<String, Object> m, String key, Path file) {
        Object v = m.get(key);
        if (v instanceof Integer i) {
            return i;
        }
        throw fail(file, "field '" + key + "' must be an integer");
    }

    private <E extends Enum<E>> E enumValue(Class<E> type, String value, Path file) {
        try {
            return Enum.valueOf(type, value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw fail(file, "invalid " + type.getSimpleName() + " '" + value + "'");
        }
    }

    private IllegalArgumentException fail(Path file, String message) {
        return new IllegalArgumentException(file.getFileName() + ": " + message + " [" + file + "]");
    }
}
