package com.ertag.service.config;

import com.ertag.db.dao.ApiKeyDao;
import com.ertag.db.dao.ModelDao;
import com.ertag.db.dao.ProviderDao;
import com.ertag.model.AiKey;
import com.ertag.model.AiModel;
import com.ertag.model.AiProvider;
import com.ertag.model.ApiKey;
import com.ertag.model.Provider;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Провайдер настроек, получающий данные из базы данных PostgreSQL.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-19
 */
public class DatabaseSettingsProvider implements SettingsProvider {

    private final ProviderDao providerDao = new ProviderDao();
    private final ApiKeyDao apiKeyDao = new ApiKeyDao();
    private final ModelDao modelDao = new ModelDao();

    @Override
    public List<AiProvider> getAllProviders() {
        List<AiProvider> result = new ArrayList<>();
        try {
            List<Provider> dbProviders = providerDao.getAll();

            for (Provider dbProv : dbProviders) {
                // 1. Получаем модели для провайдера
                List<AiModel> dbModels = modelDao.findByProviderId(dbProv.getId());
                List<String> modelNames = new ArrayList<>();
                for (AiModel m : dbModels) {
                    modelNames.add(m.getModelName());
                }

                // 2. Получаем ключи для провайдера
                List<ApiKey> dbKeys = apiKeyDao.findByProviderId(dbProv.getId());
                List<AiKey> aiKeys = new ArrayList<>();
                for (ApiKey k : dbKeys) {
                    // Привязываем все модели провайдера к каждому ключу
                    aiKeys.add(new AiKey(k.getAlias(), k.getKeyValue(), modelNames));
                }

                // 3. Собираем AiProvider
                AiProvider aiProvider = new AiProvider(
                        String.valueOf(dbProv.getId()), // ID в виде строки
                        dbProv.getProviderName(),
                        dbProv.getApiUrl(),
                        dbProv.getProviderName().toLowerCase(), // предполагаем, что тип = имя (aiai)
                        aiKeys
                );
                result.add(aiProvider);
            }
        } catch (SQLException e) {
            System.err.println("Ошибка при чтении настроек из БД: " + e.getMessage());
        }
        return result;
    }

    @Override
    public AiProvider getProviderById(String id) {
        // Пока не используется, но можно реализовать аналогично
        return getAllProviders().stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElse(null);
    }

    @Override
    public AiProvider getDefaultProvider() {
        List<AiProvider> all = getAllProviders();
        return all.isEmpty() ? null : all.get(0);
    }
}