package com.ertag.model;

import java.nio.file.Path;

/**
 * Модель музыкального трека, содержащая путь к файлу и его теги.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-15
 */
public class Track {
    private final Path path;
    private String title;
    private String artist;
    private String album;
    private String albumArtist;
    private String year;
    private String genre;
    private String composer;
    private String conductor;
    private String lyricist;
    private String lyrics;
    private String comment;
    private String description;
    private String organization;
    private String labelNo;
    private String copyright;
    private String encodedBy;

    public Track(Path path) {
        this.path = path;
    }

    // --- Геттеры и сеттеры ---

    public Path getPath() { return path; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getArtist() { return artist; }
    public void setArtist(String artist) { this.artist = artist; }

    public String getAlbum() { return album; }
    public void setAlbum(String album) { this.album = album; }

    public String getAlbumArtist() { return albumArtist; }
    public void setAlbumArtist(String albumArtist) { this.albumArtist = albumArtist; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public String getComposer() { return composer; }
    public void setComposer(String composer) { this.composer = composer; }

    public String getConductor() { return conductor; }
    public void setConductor(String conductor) { this.conductor = conductor; }

    public String getLyricist() { return lyricist; }
    public void setLyricist(String lyricist) { this.lyricist = lyricist; }

    public String getLyrics() { return lyrics; }
    public void setLyrics(String lyrics) { this.lyrics = lyrics; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }

    public String getLabelNo() { return labelNo; }
    public void setLabelNo(String labelNo) { this.labelNo = labelNo; }

    public String getCopyright() { return copyright; }
    public void setCopyright(String copyright) { this.copyright = copyright; }

    public String getEncodedBy() { return encodedBy; }
    public void setEncodedBy(String encodedBy) { this.encodedBy = encodedBy; }
}