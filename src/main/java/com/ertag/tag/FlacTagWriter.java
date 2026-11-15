package com.ertag.tag;

import com.ertag.model.TagType;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.vorbiscomment.VorbisCommentTag;

import java.nio.file.Path;

/**
 * Класс для записи тегов в FLAC-файлы.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class FlacTagWriter {

    public void writeTag(Path filePath, TagType tagType, String value) throws Exception {
        AudioFile audioFile = AudioFileIO.read(filePath.toFile());
        Tag tag = audioFile.getTagOrCreateAndSetDefault();

        String tagName = com.ertag.tag.TagMapper.toTagName(tagType);

        FieldKey fieldKey = getStandardFieldKey(tagType);
        if (fieldKey != null) {
            tag.setField(fieldKey, value);
        } else {
            // Для FLAC-тегов используем VorbisCommentTag
            if (tag instanceof VorbisCommentTag vorbisTag) {
                vorbisTag.setField(tagName, value);
            } else {
                throw new IllegalArgumentException("Тег не поддерживает произвольные поля: " + tagName);
            }
        }

        AudioFileIO.write(audioFile);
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