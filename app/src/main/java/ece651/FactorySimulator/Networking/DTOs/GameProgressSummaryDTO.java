package ece651.FactorySimulator.Networking.DTOs;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

public class GameProgressSummaryDTO {
    @JsonProperty("id")
    private long id;
    @JsonProperty("name")
    private String name;
    @JsonProperty("created_at")
    private long createdAt;
    @JsonProperty("last_updated")
    private long lastUpdated;

    public long getID() {
        return id;
    }

    public void setID(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(long lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public GameProgressSummaryDTO() {

    }

    public GameProgressSummaryDTO(long id, String name, Instant createdAt, Instant lastUpdated) {
        this.id = id;
        this.name = name;
        this.createdAt = createdAt.getEpochSecond();
        this.lastUpdated = lastUpdated.getEpochSecond();
    }
}
