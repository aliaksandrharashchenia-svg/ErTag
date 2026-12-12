package com.ertag.model;

import java.time.LocalDateTime;

/**
 * Модель записи в таблице square_directory (директории исполнителя для доски исполнителей).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-12
 */

public class SquareDirectory {
    private long id;
    private long squareId;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime closedAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getSquareId() { return squareId; }
    public void setSquareId(long squareId) { this.squareId = squareId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getClosedAt() { return closedAt; }
    public void setClosedAt(LocalDateTime closedAt) { this.closedAt = closedAt; }
}