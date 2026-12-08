package ua.edu.lab.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class ApiClient {
    private static final String BASE = "http://localhost:8080/subscription-server/api/records";
    private final HttpClient http = HttpClient.newHttpClient();
    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());

    public List<Record> getAll() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + "?format=json")).GET().build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        check(response);
        return mapper.readValue(response.body(), new TypeReference<List<Record>>() {});
    }

    public void save(Record record) throws Exception {
        boolean update = record.getId() > 0;
        String body = mapper.writeValueAsString(record);
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE))
                .header("Content-Type", "application/json; charset=UTF-8")
                .method(update ? "PUT" : "POST", HttpRequest.BodyPublishers.ofString(body))
                .build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        check(response);
    }

    public void delete(int id) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + "?id=" + id))
                .DELETE().build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        check(response);
    }

    public Map<String, Integer> getStatistics() throws Exception {
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + "?stats=true")).GET().build();
        HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
        check(response);
        return mapper.readValue(response.body(), new TypeReference<Map<String, Integer>>() {});
    }

    private void check(HttpResponse<String> response) {
        if (response.statusCode() < 200 || response.statusCode() >= 300)
            throw new RuntimeException("HTTP " + response.statusCode() + ": " + response.body());
    }
}
