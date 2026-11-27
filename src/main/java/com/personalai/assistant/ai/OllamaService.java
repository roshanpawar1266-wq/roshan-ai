package com.personalai.assistant.ai;


import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class OllamaService implements AiProvider {

    private  final RestClient restClient;

    public OllamaService(){
        this.restClient =   RestClient.builder()
                .baseUrl("http://localhost:11434")
                .build();
    }

    @Override
    public String generateResponse(String message) {

        Map<String, Object> options = Map.of(
                "num_predict", 800,
                "temperature", 0.1
        );

        Map<String, Object> request = Map.of(
                "model", "qwen2.5:1.5b",
                "prompt", message,
                "stream", false,
                "options", options
        );

        Map response = restClient.post()
                .uri("/api/generate")
                .body(request)
                .retrieve()
                .body(Map.class);

        return String.valueOf(response.get("response"));
    }

}
