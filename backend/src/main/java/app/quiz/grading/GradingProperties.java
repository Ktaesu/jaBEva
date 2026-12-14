package app.quiz.grading;

import java.time.ZoneId;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

@ConfigurationProperties("grading")
public record GradingProperties(
        @DefaultValue("70") int passScore,
        @DefaultValue("2000") int maxAnswerLength,
        @DefaultValue("20") int timeoutSeconds,
        @DefaultValue Quota quota,
        @DefaultValue("Asia/Seoul") ZoneId zone,
        @DefaultValue Gemini gemini) {

    public record Quota(
            @DefaultValue("10") int perIpPerDay,
            @DefaultValue("350") int globalPerDay,
            @DefaultValue("1") int trustedProxyHops,
            @DefaultValue("") String clientIpHeader,
            @DefaultValue("") String edgeSecret) {

        /** Never print the secret. */
        @Override
        public String toString() {
            return "Quota[perIpPerDay=" + perIpPerDay + ", globalPerDay=" + globalPerDay
                    + ", trustedProxyHops=" + trustedProxyHops + ", clientIpHeader=" + clientIpHeader
                    + ", edgeSecret=" + (edgeSecret.isEmpty() ? "<unset>" : "<set>") + "]";
        }
    }

    public record Gemini(
            @DefaultValue("") String apiKey,
            @DefaultValue("gemini-3.5-flash-lite") String model,
            @DefaultValue("https://generativelanguage.googleapis.com/v1beta") String baseUrl) {

        /** Never print the key. */
        @Override
        public String toString() {
            return "Gemini[model=" + model + ", baseUrl=" + baseUrl + ", apiKey=" + (apiKey.isBlank() ? "<unset>" : "<set>") + "]";
        }
    }
}
