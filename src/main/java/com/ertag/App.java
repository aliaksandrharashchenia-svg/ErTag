package com.ertag;

import com.ertag.model.Track;
import com.ertag.service.LibraryScanner;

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
        System.out.print("Введите путь к корневой папке с музыкой: ");
        String inputPath = scanner.nextLine().trim();
        Path rootPath = Paths.get(inputPath);

        LibraryScanner scannerService = new LibraryScanner();

        try {
            System.out.println("Сканирование...");
            Map<String, List<Track>> library = scannerService.scan(rootPath);

            System.out.println("\n--- РЕЗУЛЬТАТ ГРУППИРОВКИ ---");
            System.out.println("Уникальных альбомов найдено: " + library.size());

            for (Map.Entry<String, List<Track>> entry : library.entrySet()) {
                String albumName = entry.getKey();
                List<Track> tracks = entry.getValue();

                System.out.println("\nАльбом: " + albumName + " (треков: " + tracks.size() + ")");
                for (Track track : tracks) {
                    System.out.println("  - " + track.getTitle() + " (" + track.getArtist() + ")");
                }
            }

        } catch (Exception e) {
            System.err.println("Ошибка при сканировании: " + e.getMessage());
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}