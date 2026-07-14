package com.emp.model;

import java.time.LocalDateTime;

public class Position {
    private int id;
    private String positionName;
    private String description;
    private LocalDateTime createdAt;

    public Position() {}

    public Position(int id, String positionName, String description, LocalDateTime createdAt) {
        this.id = id;
        this.positionName = positionName;
        this.description = description;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPositionName() { return positionName; }
    public void setPositionName(String positionName) { this.positionName = positionName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return positionName;
    }
}
