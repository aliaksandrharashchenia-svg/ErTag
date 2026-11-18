package com.ertag.model;

import java.time.LocalDate;

public class ApiKey {
    private long id;
    private long providerId;
    private String alias;
    private String keyValue;
    private LocalDate expiryDate;
    private String comment;

    // Геттеры и сеттеры (сгенерируй Alt+Insert)
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getProviderId() { return providerId; }
    public void setProviderId(long providerId) { this.providerId = providerId; }
    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    public String getKeyValue() { return keyValue; }
    public void setKeyValue(String keyValue) { this.keyValue = keyValue; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    @Override
    public String toString() {
        return alias + " (" + (expiryDate != null ? "до " + expiryDate : "бессрочный") + ")";
    }
}