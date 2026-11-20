package com.ertag.service.config;

import com.ertag.db.dao.ApiKeyDao;
import com.ertag.db.dao.ModelDao;
import com.ertag.db.dao.ProviderDao;
import com.ertag.model.AiKey;
import com.ertag.model.AiModel;
import com.ertag.model.AiProvider;
import com.ertag.model.ApiKey;
import com.ertag.model.Provider;
import org.springframework.stereotype.Service;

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
@Service
public class DatabaseSettingsProvider implements SettingsProvider {

    private final ProviderDao providerDao;
    private final ApiKeyDao apiKeyDao;
    private final ModelDao modelDao;

    // Внедрение зависимостей через конструктор
    public DatabaseSettingsProvider(ProviderDao providerDao, ApiKeyDao apiKeyDao, ModelDao modelDao) {
        this.providerDao = providerDao;
        this.apiKeyDao = apiKeyDao;
        this.modelDao = modelDao;
    }

    @Override
    public List<AiProvider> getAllProviders() {
        List<AiProvider> result = new ArrayList<>();

        // В Spring JDBC мы не ловим SQLException так, как раньше,
        // Spring сам обернет их в DataAccessException, но для простоты пока оставим так.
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
                        String.valueOf(dbProv.getId()),
                        dbProv.getProviderName(),
                        dbProv.getApiUrl(),
                        dbProv.getProviderName().toLowerCase(),
                        aiKeys
                );
                result.add(aiProvider);
            }
        } catch (Exception e) {
            System.err.println("Ошибка при чтении настроек из БД: " + e.getMessage());
        }
        return result;
    }
}