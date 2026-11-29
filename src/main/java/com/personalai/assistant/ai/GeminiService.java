
package com.personalai.assistant.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

@Service
@ConditionalOnProperty(
        name = "ai.provider",
        havingValue = "gemini"
)
public class GeminiService implements AiProvider {

    private final RestClient restClient;

    @Value("${gemini.api-key}")
    private String apiKey;

    public GeminiService() {
        this.restClient = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                .build();
    }

    @Override
    public String generateResponse(String prompt) {

        Map<String, Object> request = Map.of(
                "contents", List.of(
                        Map.of(
                                "parts", List.of(
                                        Map.of("text", prompt)
                                )
                        )
                ),
                "generationConfig", Map.of(
                        "temperature", 0.1,
                        "maxOutputTokens", 800
                )
        );

        Map<?, ?> response = null;

        // Initial attempt + 3 retries
        for (int attempt = 0; attempt < 4; attempt++) {

            try {
                response = restClient.post()
                        .uri("/models/gemini-3.5-flash-lite:generateContent")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("x-goog-api-key", apiKey)
                        .body(request)
                        .retrieve()
                        .body(Map.class);

                break;

            } catch (RestClientResponseException ex) {

                int status = ex.getStatusCode().value();

                boolean retryable =
                        status == 429 ||
                                status == 500 ||
                                status == 502 ||
                                status == 503 ||
                                status == 504;

                if (!retryable || attempt == 3) {
                    throw new IllegalStateException(
                            "Gemini is temporarily unavailable. Please try again shortly.",
                            ex
                    );
                }

                long waitTime = 2000L * (1L << attempt);

                System.out.println(
                        "Gemini returned HTTP " + status +
                                ". Retrying in " + (waitTime / 1000) +
                                " seconds..."
                );

                try {
                    Thread.sleep(waitTime);
                } catch (InterruptedException interruptedException) {
                    Thread.currentThread().interrupt();

                    throw new IllegalStateException(
                            "Gemini retry was interrupted.",
                            interruptedException
                    );
                }
            }
        }

        if (response == null) {
            throw new IllegalStateException(
                    "Gemini returned an empty response."
            );
        }

        List<?> candidates = (List<?>) response.get("candidates");

        if (candidates == null || candidates.isEmpty()) {
            throw new IllegalStateException(
                    "Gemini did not return a response."
            );
        }

        Map<?, ?> candidate = (Map<?, ?>) candidates.get(0);
        Map<?, ?> content = (Map<?, ?>) candidate.get("content");
        List<?> parts = (List<?>) content.get("parts");

        if (parts == null || parts.isEmpty()) {
            throw new IllegalStateException(
                    "Gemini returned no response text."
            );
        }

        Map<?, ?> firstPart = (Map<?, ?>) parts.get(0);

        return String.valueOf(firstPart.get("text"));
    }
}
