package com.example.tasks.model;

import jakarta.persistence.*;

@Entity
@Table(name = "roadmaps")
public class Roadmap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String skillLevel; // "beginner", "medium"

    @Column(nullable = false)
    private String goal; // "internship", "placement"

    @Column(nullable = false)
    private String title;

    private String description;
    private Integer estimatedDuration; // in days
    private String category; // "DSA", "Projects", "Resume", "Interview Prep"

    // Default constructor
    public Roadmap() {
    }

    // Parameterized constructor
    public Roadmap(String skillLevel, String goal, String title, String description, Integer estimatedDuration, String category) {
        this.skillLevel = skillLevel;
        this.goal = goal;
        this.title = title;
        this.description = description;
        this.estimatedDuration = estimatedDuration;
        this.category = category;
    }

    // Getters & Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSkillLevel() {
        return skillLevel;
    }

    public void setSkillLevel(String skillLevel) {
        this.skillLevel = skillLevel;
    }

    public String getGoal() {
        return goal;
    }

    public void setGoal(String goal) {
        this.goal = goal;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getEstimatedDuration() {
        return estimatedDuration;
    }

    public void setEstimatedDuration(Integer estimatedDuration) {
        this.estimatedDuration = estimatedDuration;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}
