package com.ertag.model;

import java.util.List;

/**
 * Один API-ключ с привязанными к нему моделями.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-16
 */
public class AiKey {
    private final String alias;       // Отображаемое имя (например, "Основной", "Резервный")
    private final String apiKey;
    private final List<String> models; // Доступные модели для этого ключа

    public AiKey(String alias, String apiKey, List<String> models) {
        this.alias = alias;
        this.apiKey = apiKey;
        this.models = models;
    }

    public String getAlias() { return alias; }
    public String getApiKey() { return apiKey; }
    public List<String> getModels() { return models; }

    @Override
    public String toString() {
        return alias + " (моделей: " + models.size() + ")";
    }
}