package com.example.task61d.data.model;

public class ShareProfileRequest {

    private final String userId;
    private final String username;

    public ShareProfileRequest(String userId) {
        this(userId, null);
    }

    public ShareProfileRequest(String userId, String username) {
        this.userId = userId;
        this.username = username;
    }
}

