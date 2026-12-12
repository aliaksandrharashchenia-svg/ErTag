package com.ertag.model;

import java.time.LocalDateTime;

/**
 * Модель записи в таблице square_stage (этапы обработки для доски исполнителей).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-08
 */

public class SquareStage {
    private long id;
    private long squareId;
    private long stageId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime closedAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getSquareId() { return squareId; }
    public void setSquareId(long squareId) { this.squareId = squareId; }
    public long getStageId() { return stageId; }
    public void setStageId(long stageId) { this.stageId = stageId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
}