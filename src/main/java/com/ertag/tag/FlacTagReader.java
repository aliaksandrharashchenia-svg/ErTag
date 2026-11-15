package com.ertag.tag;

import com.ertag.model.TagType;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;

import java.nio.file.Path;

/**
 * Класс для чтения тегов из FLAC-файлов.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class FlacTagReader {

    /**
     * Читает значение указанного тега из FLAC-файла.
     *
     * @param filePath путь к файлу
     * @param tagType  бизнес-тег
     * @return значение тега или пустая строка, если тег не найден
     * @throws Exception при ошибках чтения файла
     */
    public String readTag(Path filePath, TagType tagType) throws Exception {
        AudioFile audioFile = AudioFileIO.read(filePath.toFile());
        Tag tag = audioFile.getTag();

        if (tag == null) {
            return "";
        }

        String tagName = com.ertag.tag.TagMapper.toTagName(tagType);

        // Пытаемся прочитать через стандартный FieldKey
        FieldKey fieldKey = getStandardFieldKey(tagType);
        if (fieldKey != null) {
            String value = tag.getFirst(fieldKey);
            if (!value.isEmpty()) {
                return value;
            }
        }

        // Если не нашли или ключа нет, ищем по строковому имени
        return tag.getFirst(tagName);
    }

    private FieldKey getStandardFieldKey(TagType tagType) {
        return switch (tagType) {
            case TITLE -> FieldKey.TITLE;
            case ARTIST -> FieldKey.ARTIST;
            case ALBUM -> FieldKey.ALBUM;
            case ALBUM_ARTIST -> FieldKey.ALBUM_ARTIST;
            case YEAR -> FieldKey.YEAR;
            case GENRE -> FieldKey.GENRE;
            case COMPOSER -> FieldKey.COMPOSER;
            case CONDUCTOR -> FieldKey.CONDUCTOR;
            case LYRICIST -> FieldKey.LYRICIST;
            case LYRICS -> FieldKey.LYRICS;
            case COMMENT -> FieldKey.COMMENT;
            case COPYRIGHT -> FieldKey.COPYRIGHT;
            case DESCRIPTION, ORGANIZATION, LABELNO, ENCODEDBY -> null;
        };
    }
}