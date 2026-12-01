package com.ecobike.ecobike_backend;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ChatService {

    private final RestClient client;
    private final String apiKey;
    private final String model;

    public ChatService(@Value("${gemini.api.key:}") String apiKey,
                       @Value("${gemini.model}") String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.client = RestClient.builder()
                .baseUrl("https://generativelanguage.googleapis.com/v1beta")
                .build();
    }

    // history: list of {role: "user" | "model", text: "..."} from earlier in the chat
    @SuppressWarnings("unchecked")
    public String reply(String bikeSummary, List<Map<String, String>> history, String message) {
        if (apiKey.isBlank()) {
            throw new IllegalStateException("Gemini API key is not configured");
        }

        List<Map<String, Object>> contents = new ArrayList<>();
        contents.add(turn("user",
                "We are discussing this bike. Its specifications are:\n" + bikeSummary + "\n\n"
                + "Answer questions about this bike using these facts. If a value says "
                + "'Not in dataset', say you don't know it rather than guessing. Keep answers short and clear."));
        contents.add(turn("model", "Understood. What would you like to know about this bike?"));

        for (Map<String, String> h : history) {
            contents.add(turn("model".equals(h.get("role")) ? "model" : "user", h.get("text")));
        }
        contents.add(turn("user", message));

        Map<String, Object> body = Map.of("contents", contents);

        Map<String, Object> res = client.post()
                .uri("/models/{model}:generateContent", model)
                .header("x-goog-api-key", apiKey)
                .contentType(MediaType.APPLICATION_JSON)
                .body(body)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        List<Map<String, Object>> candidates = (List<Map<String, Object>>) res.get("candidates");
        Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
        List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
        return (String) parts.get(0).get("text");
    }

    private Map<String, Object> turn(String role, String text) {
        return Map.of("role", role, "parts", List.of(Map.of("text", text)));
    }
}