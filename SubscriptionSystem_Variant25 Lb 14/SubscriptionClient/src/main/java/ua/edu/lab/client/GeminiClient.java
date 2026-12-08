package ua.edu.lab.client;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class GeminiClient {
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper();

    public String analyze(Map<String, Integer> stats, List<Record> records) throws Exception {
        String key = System.getenv("GEMINI_API_KEY");
        if (key == null || key.isBlank())
            throw new IllegalStateException("Не задано змінну середовища GEMINI_API_KEY.");

        String model = System.getenv().getOrDefault("GEMINI_MODEL", "gemini-2.0-flash");
        StringBuilder safeData = new StringBuilder();
        safeData.append("Статистика підписок: ").append(stats).append(". ");
        safeData.append("Типи та дати завершення без імен користувачів: ");
        for (Record r : records) {
            safeData.append("{тип: ").append(r.getSubscriptionType())
                    .append(", дата: ").append(r.getEndDate()).append("}; ");
        }
        String prompt = "Проаналізуй навчальні дані про підписки українською. "
                + "Не вигадуй дані. Вкажи загальну кількість, різні типи, "
                + "підписки, що завершуються в найближчі 30 днів, та короткі рекомендації. "
                + safeData;

        String requestJson = mapper.writeValueAsString(Map.of(
                "contents", List.of(Map.of("parts", List.of(Map.of("text", prompt))))
        ));
        String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/"
                + model + ":generateContent?key=" + key;

        HttpRequest request = HttpRequest.newBuilder(URI.create(endpoint))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestJson, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new RuntimeException("Gemini API повернув HTTP " + response.statusCode()
                    + ". Перевірте ключ, квоту та назву моделі.");

        JsonNode root = mapper.readTree(response.body());
        JsonNode text = root.path("candidates").path(0).path("content").path("parts").path(0).path("text");
        if (text.isMissingNode()) throw new RuntimeException("Gemini не повернув текстову відповідь.");
        return text.asText();
    }
}
