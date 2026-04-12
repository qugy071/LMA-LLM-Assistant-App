package com.example.task61d.data.model;

public class LessonTopic {

    private final String id;
    private final String title;
    private final String description;
    private final String difficulty;
    private final int estimatedMinutes;

    public LessonTopic(String id, String title, String description, String difficulty, int estimatedMinutes) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.estimatedMinutes = estimatedMinutes;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public int getEstimatedMinutes() {
        return estimatedMinutes;
    }
}
