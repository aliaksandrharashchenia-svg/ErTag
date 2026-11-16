package com.ertag;

import com.ertag.model.AiConfig;
import com.ertag.model.AiKey;
import com.ertag.model.AiProvider;
import com.ertag.model.Track;
import com.ertag.service.LibraryScanner;
import com.ertag.service.api.AiClient;
import com.ertag.service.api.AiClientException;
import com.ertag.service.api.AiClientProvider;
import com.ertag.service.config.ConstantSettingsProvider;
import com.ertag.service.config.SettingsProvider;
import com.ertag.tag.FlacTagWriter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Точка входа в приложение ErTag.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-16
 */
public class App {

    public static void main(String[] args) {
        // Отключаем болтливые логи jaudiotagger
        LogConfig.disableJaudiotaggerLogs();

        Scanner scanner = new Scanner(System.in);

        // 1. Путь к музыке
        System.out.print("Введите путь к корневой папке с музыкой: ");
        String inputPath = scanner.nextLine().trim();
        Path rootPath = Paths.get(inputPath);

        // 2. Выбор провайдера
        SettingsProvider settingsProvider = new ConstantSettingsProvider();
        List<AiProvider> providers = settingsProvider.getAllProviders();

        System.out.println("\nДоступные провайдеры:");
        for (int i = 0; i < providers.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + providers.get(i));
        }
        System.out.print("Выберите провайдера: ");
        int providerIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        AiProvider provider = providers.get(providerIdx);

        // 3. Выбор ключа
        List<AiKey> keys = provider.getKeys();
        System.out.println("\nКлючи провайдера " + provider.getName() + ":");
        for (int i = 0; i < keys.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + keys.get(i));
        }
        System.out.print("Выберите ключ: ");
        int keyIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        AiKey key = keys.get(keyIdx);

        // 4. Выбор модели
        List<String> models = key.getModels();
        System.out.println("\nМодели ключа " + key.getAlias() + ":");
        for (int i = 0; i < models.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + models.get(i));
        }
        System.out.print("Выберите модель: ");
        int modelIdx = Integer.parseInt(scanner.nextLine().trim()) - 1;
        String model = models.get(modelIdx);

        // 5. Создаем клиента и конфиг
        AiClient aiClient;
        try {
            aiClient = AiClientProvider.createClient(provider.getProviderType());
        } catch (AiClientException e) {
            System.err.println("Ошибка создания ИИ-клиента: " + e.getMessage());
            scanner.close();
            return;
        }

        AiConfig aiConfig = new AiConfig(
                provider.getProviderType(),
                provider.getBaseUrl(),
                key.getApiKey(),
                model
        );

        // 6. Сканирование
        LibraryScanner scannerService = new LibraryScanner();
        Map<String, List<Track>> library;
        try {
            System.out.println("\nСканирование...");
            library = scannerService.scan(rootPath);
        } catch (Exception e) {
            System.err.println("Критическая ошибка при сканировании: " + e.getMessage());
            scanner.close();
            return;
        }

        System.out.println("\n--- НАЧАЛО ОБОГАЩЕНИЯ ---");
        System.out.println("Уникальных альбомов: " + library.size());

        // 7. Обогащение и запись
        FlacTagWriter tagWriter = new FlacTagWriter();
        int successAlbums = 0;
        int errorAlbums = 0;

        for (Map.Entry<String, List<Track>> entry : library.entrySet()) {
            String albumName = entry.getKey();
            List<Track> tracks = entry.getValue();

            System.out.println("\nОбработка альбома: " + albumName);

            // 7.1. Теги альбома
            try {
                Map<String, String> albumTags = aiClient.getAlbumTags(aiConfig, albumName, tracks);
                System.out.println("  Получено тегов для альбома: " + albumTags.size());

                if (!albumTags.isEmpty()) {
                    for (Track track : tracks) {
                        for (Map.Entry<String, String> tagEntry : albumTags.entrySet()) {
                            try {
                                com.ertag.model.TagType tagType = com.ertag.model.TagType.valueOf(tagEntry.getKey());
                                tagWriter.writeTag(track.getPath(), tagType, tagEntry.getValue());
                            } catch (IllegalArgumentException e) {
                                System.err.println("    [SKIP] Неизвестный тег от ИИ: " + tagEntry.getKey());
                            }
                        }
                    }
                    System.out.println("  Теги альбома записаны в файлы.");
                }
                successAlbums++;
            } catch (AiClientException e) {
                System.err.println("  Ошибка получения тегов альбома: " + e.getMessage());
                errorAlbums++;
                continue;
            } catch (Exception e) {
                System.err.println("  Ошибка записи тегов альбома: " + e.getMessage());
            }

            // 7.2. Теги треков
            for (Track track : tracks) {
                try {
                    Map<String, String> trackTags = aiClient.getTrackTags(aiConfig, track);
                    if (!trackTags.isEmpty()) {
                        for (Map.Entry<String, String> tagEntry : trackTags.entrySet()) {
                            try {
                                com.ertag.model.TagType tagType = com.ertag.model.TagType.valueOf(tagEntry.getKey());
                                tagWriter.writeTag(track.getPath(), tagType, tagEntry.getValue());
                            } catch (IllegalArgumentException e) {
                                System.err.println("    [" + track.getTitle() + "] Неизвестный тег: " + tagEntry.getKey());
                            }
                        }
                        System.out.println("    [" + track.getTitle() + "] Теги записаны.");
                    }
                } catch (AiClientException e) {
                    System.err.println("    [" + track.getTitle() + "] Ошибка ИИ: " + e.getMessage());
                } catch (Exception e) {
                    System.err.println("    [" + track.getTitle() + "] Ошибка записи: " + e.getMessage());
                }
            }
        }

        System.out.println("\n--- ИТОГИ ---");
        System.out.println("Успешно обработано альбомов: " + successAlbums);
        System.out.println("Ошибок альбомов: " + errorAlbums);

        scanner.close();
    }
}