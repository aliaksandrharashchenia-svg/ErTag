package com.ertag.model;

/**
 * Конфигурация для подключения к сервису ИИ.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class AiConfig {
    private final String providerName;
    private final String apiUrl;
    private final String apiKey;
    private final String modelName;

    public AiConfig(String providerName, String apiUrl, String apiKey, String modelName) {
        this.providerName = providerName;
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.modelName = modelName;
    }

    public String getProviderName() { return providerName; }
    public String getApiUrl() { return apiUrl; }
    public String getApiKey() { return apiKey; }
    public String getModelName() { return modelName; }
}