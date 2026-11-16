package com.ertag.model;

import java.util.List;

/**
 * Провайдер ИИ с несколькими ключами.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-16
 */
public class AiProvider {
    private final String id;           // Уникальный ID ("aiai", "openai")
    private final String name;         // Отображаемое имя ("AIAI.BY")
    private final String baseUrl;
    private final String providerType; // Тип клиента ("aiai", "openai", "ollama")
    private final List<AiKey> keys;

    public AiProvider(String id, String name, String baseUrl, String providerType, List<AiKey> keys) {
        this.id = id;
        this.name = name;
        this.baseUrl = baseUrl;
        this.providerType = providerType;
        this.keys = keys;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getBaseUrl() { return baseUrl; }
    public String getProviderType() { return providerType; }
    public List<AiKey> getKeys() { return keys; }

    @Override
    public String toString() {
        return name + " [" + id + "] (ключей: " + keys.size() + ")";
    }
}