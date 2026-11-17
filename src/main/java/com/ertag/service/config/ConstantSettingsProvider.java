package com.ertag.service.config;

import com.ertag.model.AiKey;
import com.ertag.model.AiProvider;

import java.util.List;

/**
 * Провайдер настроек на основе констант (временная реализация до внедрения БД).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-16
 */
public class ConstantSettingsProvider implements SettingsProvider {

    private static final List<AiProvider> PROVIDERS = List.of(
            new AiProvider(
                    "aiai",
                    "AIAI.BY",
                    "https://api.aiai.by/v1",
                    "aiai",
                    List.of(
                            new AiKey(
                                    "Основной ключ",
                                    "sk-aiai-ALdIs8RWYkAv-lKg6X7KXS50E61fs4oV4d4WsHCkvVE", // Замени на свой реальный ключ!
                                    List.of(
                                            "deepseek-v4-flash",            // Дешевая, быстрая, Structured output
                                            "deepseek-v4-1-flash",          // Чуть дороже
                                            "deepseek-chat",                // Классика
                                            "gpt-4o",                       // Резерв
                                            "claude-3-5-sonnet-20241022"    // Резерв
                                    )
                            )
                    )
            )
    );

    @Override
    public List<AiProvider> getAllProviders() {
        return PROVIDERS;
    }

    @Override
    public AiProvider getProviderById(String id) {
        return PROVIDERS.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public AiProvider getDefaultProvider() {
        return PROVIDERS.get(0);
    }
}