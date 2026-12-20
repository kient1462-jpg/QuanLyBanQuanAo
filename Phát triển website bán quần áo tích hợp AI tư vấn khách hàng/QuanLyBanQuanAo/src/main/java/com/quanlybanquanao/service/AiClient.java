package com.quanlybanquanao.service;

import com.fasterxml.jackson.databind.*;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.*;

@Service
public class AiClient {
    private static final Logger log = LoggerFactory.getLogger(AiClient.class);
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    private final ObjectMapper json;
    private final String apiKey, baseUrl, model;
    private final int timeout;

    public AiClient(ObjectMapper json, @Value("${ai.api-key}") String apiKey, @Value("${ai.base-url}") String baseUrl,
                    @Value("${ai.model}") String model, @Value("${ai.timeout-giay}") int timeout) {
        this.json = json; this.apiKey = apiKey.trim(); this.baseUrl = baseUrl.replaceAll("/+$", "");
        this.model = model; this.timeout = timeout;
    }

    public boolean sanSang() { return !apiKey.isEmpty(); }

    public record LuotChat(String role, String content) {}

    public Optional<String> hoi(String heThong, List<LuotChat> lichSu, String cauHoi) {
        List<Object> tin = new ArrayList<>();
        tin.add(Map.of("role", "system", "content", heThong));
        lichSu.forEach(l -> tin.add(Map.of("role", l.role(), "content", l.content())));
        tin.add(Map.of("role", "user", "content", cauHoi));
        return goi(tin);
    }

    public Optional<String> hoiKemAnh(String cauHoi, byte[] anhJpeg) {
        String url = "data:image/jpeg;base64," + Base64.getEncoder().encodeToString(anhJpeg);
        return goi(List.of(Map.of("role", "user", "content", List.of(
                Map.of("type", "text", "text", cauHoi),
                Map.of("type", "image_url", "image_url", Map.of("url", url))))));
    }

    private Optional<String> goi(List<?> tinNhan) {
        if (!sanSang()) return Optional.empty();
        try {
            String body = json.writeValueAsString(Map.of("model", model, "messages", tinNhan));
            HttpRequest req = HttpRequest.newBuilder(URI.create(baseUrl + "/chat/completions"))
                    .timeout(Duration.ofSeconds(timeout))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();
            HttpResponse<String> res = http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            if (res.statusCode() != 200) {
                log.warn("API AI trả về mã {} (kiểm tra AI_API_KEY, AI_MODEL, hạn mức)", res.statusCode());
                return Optional.empty();
            }
            JsonNode nd = json.readTree(res.body()).path("choices").path(0).path("message").path("content");
            return nd.isTextual() && !nd.asText().isBlank() ? Optional.of(nd.asText().trim()) : Optional.empty();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return Optional.empty();
        } catch (Exception e) {
            log.warn("Không gọi được API AI: {}", e.getClass().getSimpleName());
            return Optional.empty();
        }
    }
}
