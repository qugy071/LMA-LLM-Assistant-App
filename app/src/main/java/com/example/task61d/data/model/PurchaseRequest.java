package com.example.task61d.data.model;

public class PurchaseRequest {

    private final String userId;
    private final String planName;
    private final String username;
    private final String email;

    public PurchaseRequest(String userId, String planName) {
        this(userId, planName, null, null);
    }

    public PurchaseRequest(String userId, String planName, String username, String email) {
        this.userId = userId;
        this.planName = planName;
        this.username = username;
        this.email = email;
    }
}

