package com.ertag.ui;

import com.ertag.model.AiConfig;
import com.ertag.model.AiKey;
import com.ertag.model.AiProvider;
import com.ertag.model.TagType;
import com.ertag.model.Track;
import com.ertag.service.LibraryScanner;
import com.ertag.service.api.AiClient;
import com.ertag.service.api.AiClientException;
import com.ertag.service.api.AiClientProvider;
import com.ertag.service.config.DatabaseSettingsProvider;
import com.ertag.service.config.SettingsProvider;
import com.ertag.tag.FlacTagWriter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.logging.Logger;

/**
 * Консольный интерфейс приложения ErTag.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-17
 */
public class ConsoleUi {
    private static final Logger logger = Logger.getLogger(ConsoleUi.class.getName());
    private final Scanner scanner = new Scanner(System.in);

    public void start() {
        System.out.print("Введите путь к корневой папке с музыкой: ");
        Path rootPath = Paths.get(scanner.nextLine().trim());

        // Выбор профиля ИИ
        SettingsProvider settingsProvider = new DatabaseSettingsProvider();
        List<AiProvider> providers = settingsProvider.getAllProviders();
        AiProvider provider = selectProvider(providers);
        AiKey key = selectKey(provider);
        String model = selectModel(key);

        // Создание клиента
        AiClient aiClient;
        try {
            aiClient = AiClientProvider.createClient(provider.getProviderType());
        } catch (AiClientException e) {
            logger.severe("Ошибка создания ИИ-клиента: " + e.getMessage());
            return;
        }
        AiConfig aiConfig = new AiConfig(provider.getProviderType(), provider.getBaseUrl(), key.getApiKey(), model);

        // Выбор тегов для треков (гибкий список)
        List<TagType> selectedTrackTags = selectTrackTags();

        // Сканирование
        LibraryScanner scannerService = new LibraryScanner();
        Map<String, List<Track>> library;
        try {
            System.out.println("\nСканирование...");
            library = scannerService.scan(rootPath);
        } catch (Exception e) {
            logger.severe("Критическая ошибка при сканировании: " + e.getMessage());
            return;
        }

        System.out.println("\n--- НАЧАЛО ОБОГАЩЕНИЯ ---");
        System.out.println("Уникальных альбомов: " + library.size());

        // Обогащение
        FlacTagWriter tagWriter = new FlacTagWriter();
        int successAlbums = 0;
        int errorAlbums = 0;

        for (Map.Entry<String, List<Track>> entry : library.entrySet()) {
            String albumName = entry.getKey();
            List<Track> tracks = entry.getValue();
            System.out.println("\nОбработка альбома: " + albumName);

            try {
                // 1. Теги альбома
                Map<String, String> albumTags = aiClient.getAlbumTags(aiConfig, albumName, tracks);
                System.out.println("  Получено тегов для альбома: " + albumTags.size());

                if (!albumTags.isEmpty()) {
                    for (Track track : tracks) {
                        for (Map.Entry<String, String> tagEntry : albumTags.entrySet()) {
                            try {
                                TagType tagType = TagType.valueOf(tagEntry.getKey());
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
                logger.warning("  Ошибка получения тегов альбома: " + e.getMessage());
                errorAlbums++;
                continue;
            } catch (Exception e) {
                logger.warning("  Ошибка записи тегов альбома: " + e.getMessage());
            }

            // 2. Теги треков (батчем)
            try {
                Map<String, Map<String, String>> batchTags = aiClient.getTrackTagsBatch(aiConfig, tracks, selectedTrackTags);
                for (Track track : tracks) {
                    Map<String, String> trackTags = batchTags.get(track.getTitle());
                    if (trackTags != null && !trackTags.isEmpty()) {
                        for (Map.Entry<String, String> tagEntry : trackTags.entrySet()) {
                            try {
                                TagType tagType = TagType.valueOf(tagEntry.getKey());
                                tagWriter.writeTag(track.getPath(), tagType, tagEntry.getValue());
                            } catch (IllegalArgumentException e) {
                                System.err.println("    [" + track.getTitle() + "] Неизвестный тег: " + tagEntry.getKey());
                            } catch (Exception e) {
                                System.err.println("    [" + track.getTitle() + "] Ошибка записи тега: " + e.getMessage());
                            }
                        }
                        System.out.println("    [" + track.getTitle() + "] Теги записаны.");
                    } else {
                        System.out.println("    [" + track.getTitle() + "] ИИ не вернул теги.");
                    }
                }
            } catch (AiClientException e) {
                logger.warning("  Ошибка получения тегов треков (батч): " + e.getMessage());
            }
        }

        System.out.println("\n--- ИТОГИ ---");
        System.out.println("Успешно обработано альбомов: " + successAlbums);
        System.out.println("Ошибок альбомов: " + errorAlbums);
    }

    /* TODO: Определиться с логикой выбора тегов.
    TODO: текст песни - нужен перевод?
    TODO: сопоставить английские и русские названия тегов
    TODO: история создания альбома
    TODO: история создания трека
    TODO: об исполнителе
// Сейчас альбомные теги (ORGANIZATION, LABELNO, COPYRIGHT, COMMENT)
// запрашиваются жестко, независимо от выбора пользователя.
    // --- Вспомогательные методы выбора ---
*/
    private AiProvider selectProvider(List<AiProvider> providers) {
        System.out.println("\nДоступные провайдеры:");
        for (int i = 0; i < providers.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + providers.get(i));
        }
        return providers.get(readInt("Выберите провайдера: ") - 1);
    }

    private AiKey selectKey(AiProvider provider) {
        List<AiKey> keys = provider.getKeys();
        System.out.println("\nКлючи провайдера " + provider.getName() + ":");
        for (int i = 0; i < keys.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + keys.get(i));
        }
        return keys.get(readInt("Выберите ключ: ") - 1);
    }

    private String selectModel(AiKey key) {
        List<String> models = key.getModels();
        System.out.println("\nМодели ключа " + key.getAlias() + ":");
        for (int i = 0; i < models.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + models.get(i));
        }
        return models.get(readInt("Выберите модель: ") - 1);
    }

    private List<TagType> selectTrackTags() {
        System.out.println("\nДоступные теги для треков:");
        TagType[] allTags = TagType.values();

        for (int i = 0; i < allTags.length; i++) {
            System.out.printf("  %2d - %s%n", (i + 1), allTags[i]);
        }

        System.out.print("\nВведите номера тегов через запятую (например, 1,3,5): ");
        String input = scanner.nextLine().trim();

        List<TagType> selected = new ArrayList<>();
        for (String part : input.split(",")) {
            try {
                int index = Integer.parseInt(part.trim()) - 1;
                if (index >= 0 && index < allTags.length) {
                    selected.add(allTags[index]);
                } else {
                    System.out.println("  [WARN] Тег с номером " + (index + 1) + " не существует. Пропущен.");
                }
            } catch (NumberFormatException ignored) {}
        }

        if (selected.isEmpty()) {
            System.out.println("  [WARN] Вы не выбрали ни одного тега. Будут запрашиваться только теги альбома.");
        }

        return selected;
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите число.");
            }
        }
    }
}