package com.example.task61d.data.model;

public class PlanStatus {

    private String userId;
    private String username;
    private String email;
    private String currentPlan;
    private String purchasedAt;
    private String updatedAt;

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getCurrentPlan() {
        return currentPlan == null ? "Starter" : currentPlan;
    }

    public String getPurchasedAt() {
        return purchasedAt;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}

