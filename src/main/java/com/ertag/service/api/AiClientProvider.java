package com.ertag.service.api;

/**
 * Фабрика для создания клиентов ИИ.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class AiClientProvider {
    public static AiClient createClient(String providerName) throws AiClientException {
        if (providerName == null || providerName.isBlank()) {
            throw new AiClientException("Имя провайдера ИИ не указано");
        }
        return switch (providerName.toLowerCase()) {
            case "mock" -> new MockAiClient();
            case "aiai" -> new HttpAiClient();
            default -> throw new AiClientException("Неизвестный провайдер ИИ: " + providerName);
        };
    }
}