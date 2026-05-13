package com.example.task61d.data.repository;

import com.example.task61d.data.model.ProfileResponse;
import com.example.task61d.data.model.PublicProfileResponse;
import com.example.task61d.data.model.PublicProfileShareResponse;
import com.example.task61d.data.model.ShareProfileRequest;
import com.example.task61d.data.remote.ApiClient;
import com.example.task61d.data.remote.LearningAssistantApi;
import com.example.task61d.data.remote.RemoteResultHandler;
import com.example.task61d.util.ResultCallback;

public class ProfileRepository {

    private static ProfileRepository instance;
    private final LearningAssistantApi api;

    private ProfileRepository() {
        api = ApiClient.getLearningAssistantApi();
    }

    public static synchronized ProfileRepository getInstance() {
        if (instance == null) {
            instance = new ProfileRepository();
        }
        return instance;
    }

    public void getProfile(String userId, ResultCallback<ProfileResponse> callback) {
        RemoteResultHandler.enqueue(api.getProfile(userId), callback);
    }

    public void createOrGetShareProfile(String userId, String username,
                                        ResultCallback<PublicProfileShareResponse> callback) {
        RemoteResultHandler.enqueue(
                api.createOrGetShareProfile(new ShareProfileRequest(userId, username)),
                callback
        );
    }

    public void createOrGetShareProfile(String userId, ResultCallback<PublicProfileShareResponse> callback) {
        createOrGetShareProfile(userId, null, callback);
    }

    public void getPublicProfile(String shareToken, ResultCallback<PublicProfileResponse> callback) {
        RemoteResultHandler.enqueue(api.getPublicProfile(shareToken), callback);
    }
}

