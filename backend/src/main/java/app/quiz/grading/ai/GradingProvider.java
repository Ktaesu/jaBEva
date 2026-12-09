package app.quiz.grading.ai;

/** LLM backend for essay grading. Implementations must never put the API key or the answer in errors/logs. */
public interface GradingProvider {

    /**
     * Returns the raw text (expected to be a JSON string) the model produced.
     *
     * @throws GradingProviderException on timeout or any provider failure
     */
    String generate(String systemPrompt, String userPrompt);
}
