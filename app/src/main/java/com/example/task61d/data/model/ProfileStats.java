package com.example.task61d.data.model;

public class ProfileStats {

    private String userId;
    private String username;
    private String email;
    private int totalQuestions;
    private int correctlyAnswered;
    private int incorrectAnswers;
    private int totalInteractions;
    private int learningProgress;
    private int streak;
    private String currentPlan;
    private String lastUpdatedAt;

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectlyAnswered() {
        return correctlyAnswered;
    }

    public int getIncorrectAnswers() {
        return incorrectAnswers;
    }

    public int getTotalInteractions() {
        return totalInteractions;
    }

    public int getLearningProgress() {
        return learningProgress;
    }

    public int getStreak() {
        return streak;
    }

    public String getCurrentPlan() {
        return currentPlan == null ? "Starter" : currentPlan;
    }

    public String getLastUpdatedAt() {
        return lastUpdatedAt;
    }
}

