package com.ertag.service.api;

import com.ertag.model.AiConfig;
import com.ertag.model.TagType;
import com.ertag.model.Track;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * HTTP-клиент для работы с OpenAI-совместимым API (aiai.by).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-16
 */
public class HttpAiClient implements AiClient {

    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final Gson gson = new Gson();

    @Override
    public Map<String, String> getAlbumTags(AiConfig config, String albumName, List<Track> tracks) throws AiClientException {
        String prompt = "Ты — музыкальный эксперт. Верни JSON с тегами для альбома '" + albumName + "'. " +
                "Поля: ORGANIZATION (издатель/лейбл), LABELNO (каталожный номер), COPYRIGHT (копирайт), COMMENT (краткая история альбома). " +
                "Ответ должен быть строго в формате JSON, без пояснений и без Markdown-обертки.";

        String rawJson = executeRawRequest(config, prompt);
        return parseFlatJson(rawJson);
    }

    @Override
    public Map<String, Map<String, String>> getTrackTagsBatch(AiConfig config, List<Track> tracks, List<TagType> tags) throws AiClientException {
        StringBuilder trackList = new StringBuilder();
        for (Track track : tracks) {
            trackList.append("- ").append(track.getTitle()).append("\n");
        }

        StringBuilder fields = new StringBuilder();
        for (TagType tag : tags) {
            fields.append(tag.name()).append(", ");
        }

        String prompt = "Ты — музыкальный эксперт. Верни JSON-объект, где ключи — это названия треков, а значения — объекты с тегами. " +
                "Список треков:\n" + trackList +
                "Поля для заполнения: " + fields +
                "Ответ должен быть строго в формате JSON, без пояснений и без Markdown-обертки.";

        String rawJson = executeRawRequest(config, prompt);
        return parseNestedJson(rawJson);
    }

    private String executeRawRequest(AiConfig config, String prompt) throws AiClientException {
        try {
            JsonObject message = new JsonObject();
            message.addProperty("role", "user");
            message.addProperty("content", prompt);

            JsonArray messages = new JsonArray();
            messages.add(message);

            JsonObject requestBody = new JsonObject();
            requestBody.addProperty("model", config.getModelName());
            requestBody.add("messages", messages);

            String jsonBody = gson.toJson(requestBody);

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(config.getApiUrl() + "/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + config.getApiKey())
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                throw new AiClientException("API вернул ошибку: " + response.statusCode() + " - " + response.body());
            }

            JsonObject jsonResponse = JsonParser.parseString(response.body()).getAsJsonObject();
            String content = jsonResponse.getAsJsonArray("choices")
                    .get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

            content = content.replaceAll("^```json\\s*", "").replaceAll("```$", "").trim();

            if (!content.endsWith("}")) {
                content = content + "\"}";
            }
            return content;

        } catch (AiClientException e) {
            throw e;
        } catch (Exception e) {
            throw new AiClientException("Ошибка при запросе к API: " + e.getMessage(), e);
        }
    }

    private Map<String, String> parseFlatJson(String content) throws AiClientException {
        Map<String, String> tags = new HashMap<>();
        try {
            JsonObject tagsJson = JsonParser.parseString(content).getAsJsonObject();
            for (String key : tagsJson.keySet()) {
                var value = tagsJson.get(key);
                if (value != null && !value.isJsonNull()) {
                    tags.put(key, value.getAsString());
                }
            }
        } catch (Exception e) {
            throw new AiClientException("Ошибка парсинга JSON: " + e.getMessage(), e);
        }
        return tags;
    }

    private Map<String, Map<String, String>> parseNestedJson(String content) throws AiClientException {
        Map<String, Map<String, String>> result = new HashMap<>();
        try {
            JsonObject root = JsonParser.parseString(content).getAsJsonObject();
            for (String trackTitle : root.keySet()) {
                JsonObject tagsObj = root.getAsJsonObject(trackTitle);
                Map<String, String> trackTags = new HashMap<>();
                for (String tagKey : tagsObj.keySet()) {
                    var val = tagsObj.get(tagKey);
                    if (val != null && !val.isJsonNull()) {
                        trackTags.put(tagKey, val.getAsString());
                    }
                }
                result.put(trackTitle, trackTags);
            }
        } catch (Exception e) {
            throw new AiClientException("Ошибка парсинга вложенного JSON: " + e.getMessage(), e);
        }
        return result;
    }
}