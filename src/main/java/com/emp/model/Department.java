package com.emp.model;

import java.time.LocalDateTime;

public class Department {
    private int id;
    private String departmentName;
    private String description;
    private LocalDateTime createdAt;

    public Department() {}

    public Department(int id, String departmentName, String description, LocalDateTime createdAt) {
        this.id = id;
        this.departmentName = departmentName;
        this.description = description;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return departmentName;
    }
}
