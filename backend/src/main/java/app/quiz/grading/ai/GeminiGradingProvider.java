package app.quiz.grading.ai;

import app.quiz.grading.GradingProperties;
import app.quiz.grading.ai.GradingProviderException.Reason;
import java.net.SocketTimeoutException;
import java.net.http.HttpClient;
import java.net.http.HttpTimeoutException;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeoutException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Gemini {@code generateContent} (REST) provider. Registered only when an API key is configured.
 * Errors never carry the key, the prompts, or the upstream response body.
 */
@Component
@ConditionalOnExpression("!'${grading.gemini.api-key:}'.isBlank()")
public class GeminiGradingProvider implements GradingProvider {

    private static final Logger log = LoggerFactory.getLogger(GeminiGradingProvider.class);
    private static final String API_KEY_HEADER = "x-goog-api-key";

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final RestClient client;
    private final String apiKey;
    private final String model;

    @Autowired
    public GeminiGradingProvider(GradingProperties props) {
        this(props, buildClient(props));
    }

    GeminiGradingProvider(GradingProperties props, RestClient client) {
        this.client = client;
        this.apiKey = props.gemini().apiKey();
        this.model = props.gemini().model();
    }

    private static RestClient buildClient(GradingProperties props) {
        Duration timeout = Duration.ofSeconds(props.timeoutSeconds());
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(timeout).build());
        factory.setReadTimeout(timeout);
        return RestClient.builder().baseUrl(props.gemini().baseUrl()).requestFactory(factory).build();
    }

    @Override
    public String generate(String systemPrompt, String userPrompt) {
        String body = requestBody(systemPrompt, userPrompt);
        String response;
        try {
            response = client.post()
                    .uri("/models/{model}:generateContent", model)
                    .header(API_KEY_HEADER, apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(body)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException e) {
            if (e instanceof RestClientResponseException re) {
                // Status only: never log the key, the prompts or the upstream body.
                log.warn("Gemini returned HTTP {}", re.getStatusCode().value());
            }
            throw new GradingProviderException(isTimeout(e) ? Reason.TIMEOUT : Reason.ERROR);
        }
        return extractText(response);
    }

    private String requestBody(String systemPrompt, String userPrompt) {
        Map<String, Object> root = new LinkedHashMap<>();
        root.put("systemInstruction", Map.of("parts", List.of(Map.of("text", systemPrompt))));
        root.put("contents", List.of(Map.of("role", "user", "parts", List.of(Map.of("text", userPrompt)))));
        root.put("generationConfig", Map.of("temperature", 0, "responseMimeType", "application/json"));
        return mapper.writeValueAsString(root);
    }

    private String extractText(String response) {
        try {
            JsonNode parts = mapper.readTree(response).path("candidates").path(0).path("content").path("parts");
            if (!parts.isArray()) {
                throw new GradingProviderException(Reason.ERROR);
            }
            StringBuilder text = new StringBuilder();
            for (JsonNode part : parts) {
                if (!part.path("thought").asBoolean(false) && part.path("text").isString()) {
                    text.append(part.get("text").stringValue());
                }
            }
            if (text.isEmpty()) {
                throw new GradingProviderException(Reason.ERROR);
            }
            return text.toString();
        } catch (JacksonException | IllegalArgumentException e) {
            throw new GradingProviderException(Reason.ERROR);
        }
    }

    private static boolean isTimeout(Throwable e) {
        for (Throwable t = e; t != null; t = t.getCause()) {
            if (t instanceof SocketTimeoutException || t instanceof HttpTimeoutException
                    || t instanceof TimeoutException) {
                return true;
            }
        }
        return false;
    }
}
