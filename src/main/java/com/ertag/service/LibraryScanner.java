package com.ertag.service;

import com.ertag.model.TagType;
import com.ertag.model.Track;
import com.ertag.tag.FlacTagReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

/**
 * Сканер музыкальной библиотеки. Обходит папку, читает теги и группирует треки по альбомам.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class LibraryScanner {

    private static final Logger logger = Logger.getLogger(LibraryScanner.class.getName());
    private final FlacTagReader tagReader = new FlacTagReader();

    /**
     * Рекурсивно сканирует папку и возвращает Map, где ключ - название альбома,
     * а значение - список треков этого альбома.
     *
     * @param rootPath корневая папка (например, "исполнители")
     * @return сгруппированные треки
     * @throws IOException при критических ошибках доступа к файловой системе (например, папки нет)
     */
    public Map<String, List<Track>> scan(Path rootPath) throws IOException {
        Map<String, List<Track>> library = new HashMap<>();

        if (!Files.exists(rootPath) || !Files.isDirectory(rootPath)) {
            throw new IllegalArgumentException("Указанный путь не является папкой: " + rootPath);
        }

        List<Path> flacFiles;
        try (Stream<Path> stream = Files.walk(rootPath)) {
            flacFiles = stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.toString().toLowerCase().endsWith(".flac"))
                    .toList();
        }

        System.out.println("Найдено FLAC-файлов: " + flacFiles.size());

        int successCount = 0;
        int errorCount = 0;

        for (Path flacPath : flacFiles) {
            try {
                Track track = readTrack(flacPath);

                // Если альбом не указан, используем "Без альбома"
                String albumName = track.getAlbum();
                if (albumName == null || albumName.isBlank()) {
                    albumName = "Без альбома";
                }

                library.computeIfAbsent(albumName, k -> new ArrayList<>()).add(track);
                successCount++;
            } catch (Exception e) {
                errorCount++;
                logger.log(Level.WARNING, "Не удалось прочитать файл " + flacPath.getFileName() + ": " + e.getMessage());
            }
        }

        if (errorCount > 0) {
            System.out.println("Внимание: пропущено файлов из-за ошибок чтения: " + errorCount);
        }

        logger.info("Сканирование завершено. Успешно: " + successCount + ", ошибок: " + errorCount);
        return library;
    }

    private Track readTrack(Path flacPath) throws Exception {
        Track track = new Track(flacPath);

        // Читаем только базовые теги, которые у нас уже есть
        track.setTitle(tagReader.readTag(flacPath, TagType.TITLE));
        track.setArtist(tagReader.readTag(flacPath, TagType.ARTIST));
        track.setAlbum(tagReader.readTag(flacPath, TagType.ALBUM));
        track.setAlbumArtist(tagReader.readTag(flacPath, TagType.ALBUM_ARTIST));
        track.setYear(tagReader.readTag(flacPath, TagType.YEAR));
        track.setGenre(tagReader.readTag(flacPath, TagType.GENRE));

        return track;
    }
}