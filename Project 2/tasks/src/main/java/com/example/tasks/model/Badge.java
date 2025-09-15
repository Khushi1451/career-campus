package com.example.tasks.model;

import jakarta.persistence.*;

@Entity
@Table(name = "badges")
public class Badge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;
    private String iconUrl;
    private String criteria; // "7-day streak", "Complete 20 tasks", "100 points"
    private Integer requiredValue; // 7, 20, 100, etc.

    // Default constructor
    public Badge() {
    }

    // Parameterized constructor
    public Badge(String name, String description, String iconUrl, String criteria, Integer requiredValue) {
        this.name = name;
        this.description = description;
        this.iconUrl = iconUrl;
        this.criteria = criteria;
        this.requiredValue = requiredValue;
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconUrl() {
        return iconUrl;
    }

    public void setIconUrl(String iconUrl) {
        this.iconUrl = iconUrl;
    }

    public String getCriteria() {
        return criteria;
    }

    public void setCriteria(String criteria) {
        this.criteria = criteria;
    }

    public Integer getRequiredValue() {
        return requiredValue;
    }

    public void setRequiredValue(Integer requiredValue) {
        this.requiredValue = requiredValue;
    }
}
