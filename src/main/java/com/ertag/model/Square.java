package com.ertag.model;

/**
 * Модель записи в таблице square (доска исполнителей).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-19
 */
public class Square {
    private long id;
    private String artistName;
    private String comment;
    private Long processingStageId; // ID из таблицы stage

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getArtistName() { return artistName; }
    public void setArtistName(String artistName) { this.artistName = artistName; }

    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    public Long getProcessingStageId() { return processingStageId; }
    public void setProcessingStageId(Long processingStageId) { this.processingStageId = processingStageId; }

    @Override
    public String toString() {
        return artistName + (comment != null ? " (" + comment + ")" : "");
    }
}