package com.ertag.tag;

import com.ertag.model.TagType;

/**
 * Маппер бизнес-тегов в системные имена тегов jaudiotagger.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class TagMapper {

    /**
     * Преобразует наш бизнес-тег в строковое имя тега для записи в файл.
     *
     * @param tagType наш тег
     * @return строковое имя тега (например, "ARTIST", "ORGANIZATION")
     */
    public static String toTagName(TagType tagType) {
        return switch (tagType) {
            case TITLE -> "TITLE";
            case ARTIST -> "ARTIST";
            case ALBUM -> "ALBUM";
            case ALBUM_ARTIST -> "ALBUM ARTIST"; // В FLAC часто используется с пробелом
            case YEAR -> "DATE";                 // В FLAC год пишется в DATE
            case GENRE -> "GENRE";
            case COMPOSER -> "COMPOSER";
            case CONDUCTOR -> "CONDUCTOR";
            case LYRICIST -> "LYRICIST";
            case LYRICS -> "LYRICS";
            case COMMENT -> "COMMENT";
            case DESCRIPTION -> "DESCRIPTION";
            case ORGANIZATION -> "ORGANIZATION";
            case LABELNO -> "LABELNO";
            case COPYRIGHT -> "COPYRIGHT";
            case ENCODEDBY -> "ENCODEDBY";
        };
    }
}