package com.ertag.model;

public class AiModel {
    private long id;
    private long providerId;
    private String modelName;
    private String comment;

    // Геттеры и сеттеры
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getProviderId() { return providerId; }
    public void setProviderId(long providerId) { this.providerId = providerId; }
    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    @Override
    public String toString() {
        return modelName;
    }
}