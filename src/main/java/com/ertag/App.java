package com.ertag;

import com.ertag.model.AiConfig;
import com.ertag.model.Track;
import com.ertag.service.LibraryScanner;
import com.ertag.service.api.AiClient;
import com.ertag.service.api.AiClientException;
import com.ertag.service.api.AiClientProvider;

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
 * @since 2026-11-15
 */
public class App {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // 1. Путь к музыке
        System.out.print("Введите путь к корневой папке с музыкой: ");
        String inputPath = scanner.nextLine().trim();
        Path rootPath = Paths.get(inputPath);

        // 2. Выбор провайдера ИИ
        System.out.print("Введите провайдера ИИ (mock): ");
        String provider = scanner.nextLine().trim();

        AiClient aiClient;
        try {
            aiClient = AiClientProvider.createClient(provider);
        } catch (AiClientException e) {
            System.err.println("Ошибка создания ИИ-клиента: " + e.getMessage());
            scanner.close();
            return;
        }

        // 3. Конфигурация (пока пустая, для mock не нужна)
        AiConfig aiConfig = new AiConfig(provider, "", "", "");

        // 4. Сканирование
        LibraryScanner scannerService = new LibraryScanner();
        Map<String, List<Track>> library;

        try {
            System.out.println("Сканирование...");
            library = scannerService.scan(rootPath);
        } catch (Exception e) {
            System.err.println("Критическая ошибка при сканировании: " + e.getMessage());
            scanner.close();
            return;
        }

        System.out.println("\n--- НАЧАЛО ОБОГАЩЕНИЯ ---");
        System.out.println("Уникальных альбомов: " + library.size());

        // 5. Обогащение
        int successAlbums = 0;
        int errorAlbums = 0;

        for (Map.Entry<String, List<Track>> entry : library.entrySet()) {
            String albumName = entry.getKey();
            List<Track> tracks = entry.getValue();

            System.out.println("\nОбработка альбома: " + albumName);

            // 5.1. Запрос тегов альбома
            try {
                Map<String, String> albumTags = aiClient.getAlbumTags(aiConfig, albumName, tracks);
                System.out.println("  Получено тегов для альбома: " + albumTags.size());
                // TODO: Здесь будет запись тегов в файлы (пока не пишем, чтобы не ломать)
                successAlbums++;
            } catch (AiClientException e) {
                System.err.println("  Ошибка получения тегов альбома: " + e.getMessage());
                errorAlbums++;
                continue; // Пропускаем треки этого альбома
            }

            // 5.2. Запрос тегов для каждого трека
            for (Track track : tracks) {
                try {
                    Map<String, String> trackTags = aiClient.getTrackTags(aiConfig, track);
                    if (!trackTags.isEmpty()) {
                        System.out.println("    [" + track.getTitle() + "] Получено тегов: " + trackTags.size());
                    }
                    // TODO: Здесь будет запись тегов в файл
                } catch (AiClientException e) {
                    System.err.println("    [" + track.getTitle() + "] Ошибка: " + e.getMessage());
                }
            }
        }

        System.out.println("\n--- ИТОГИ ---");
        System.out.println("Успешно обработано альбомов: " + successAlbums);
        System.out.println("Ошибок альбомов: " + errorAlbums);

        scanner.close();
    }
}