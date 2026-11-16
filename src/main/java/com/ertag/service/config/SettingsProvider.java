package com.ertag.service.config;

import com.ertag.model.AiProvider;

import java.util.List;

/**
 * Контракт для получения списка провайдеров ИИ.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-16
 */
public interface SettingsProvider {
    List<AiProvider> getAllProviders();
    AiProvider getProviderById(String id);
    AiProvider getDefaultProvider();
}