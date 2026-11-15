package tests;

import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.Tag;
import org.jaudiotagger.tag.TagField;

import java.io.File;
import java.util.Iterator;

/**
 * Утилита для вывода всех тегов FLAC-файла в консоль.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class PrintAllTag {

    public static void main(String[] args) {
        // Замени путь на свой файл
        String filePath = "F:\\MusicFlac\\FLAC\\^ABBA\\Arrival.flac";

        try {
            printAllTags(filePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void printAllTags(String filePath) throws Exception {
        AudioFile audioFile = AudioFileIO.read(new File(filePath));
        Tag tag = audioFile.getTag();

        if (tag == null) {
            System.out.println("Файл не содержит тегов");
            return;
        }

        System.out.println("Все теги в файле " + filePath + ":");
        Iterator<TagField> iterator = tag.getFields();
        while (iterator.hasNext()) {
            TagField field = iterator.next();
            System.out.println(field.getId() + " = " + field);
        }
    }
}