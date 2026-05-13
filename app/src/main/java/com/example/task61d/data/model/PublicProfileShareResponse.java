package com.example.task61d.data.model;

public class PublicProfileShareResponse {

    private String shareToken;
    private String publicProfileUrl;
    private ProfileStats publicProfileData;

    public String getShareToken() {
        return shareToken;
    }

    public String getPublicProfileUrl() {
        return publicProfileUrl;
    }

    public ProfileStats getPublicProfileData() {
        return publicProfileData;
    }
}

