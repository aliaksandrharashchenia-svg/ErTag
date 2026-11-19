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

        // Если это тестовый мок — возвращаем заглушку
        if (providerName.toLowerCase().contains("mock")) {
            return new MockAiClient();
        }

        // Для всех остальных (AIAI.BY, OpenAI, Ollama и т.д.) — используем HTTP-клиент
        return new HttpAiClient();
    }
}