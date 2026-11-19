package com.ertag.model;

/**
 * Модель записи в таблице stage (справочник этапов обработки).
 *
 * @author alex.garag
 * @version 1.0
 * @since 2026-11-19
 */
public class Stage {
    private long id;
    private String name;
    private String description;

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return name + (description != null ? " - " + description : "");
    }
}