package com.ertag.model;

public class Provider {
    private long id;
    private String providerName;
    private String apiUrl;
    private String comment;

    // Геттеры и сеттеры (сгенерируй через Alt+Insert в IntelliJ)
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getProviderName() { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }
    public String getApiUrl() { return apiUrl; }
    public void setApiUrl(String apiUrl) { this.apiUrl = apiUrl; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }

    @Override
    public String toString() {
        return providerName + " (" + apiUrl + ")";
    }
}