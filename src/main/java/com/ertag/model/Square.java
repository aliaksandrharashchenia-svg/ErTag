package com.ertag.model;
import java.time.LocalDateTime;

/**
 * DAO для работы с таблицей square_directory.
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-12-08
 */

public class Square {
    private long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() { return name; }
}