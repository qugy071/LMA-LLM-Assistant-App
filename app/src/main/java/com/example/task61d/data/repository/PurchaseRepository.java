package com.example.task61d.data.repository;

import com.example.task61d.data.model.PurchaseRequest;
import com.example.task61d.data.model.PurchaseResponse;
import com.example.task61d.data.remote.ApiClient;
import com.example.task61d.data.remote.LearningAssistantApi;
import com.example.task61d.data.remote.RemoteResultHandler;
import com.example.task61d.util.ResultCallback;

public class PurchaseRepository {

    private static PurchaseRepository instance;
    private final LearningAssistantApi api;

    private PurchaseRepository() {
        api = ApiClient.getLearningAssistantApi();
    }

    public static synchronized PurchaseRepository getInstance() {
        if (instance == null) {
            instance = new PurchaseRepository();
        }
        return instance;
    }

    public void purchasePlan(String userId, String planName, ResultCallback<PurchaseResponse> callback) {
        purchasePlan(userId, planName, null, null, callback);
    }

    public void purchasePlan(String userId, String planName, String username, String email,
                             ResultCallback<PurchaseResponse> callback) {
        RemoteResultHandler.enqueue(
                api.purchasePlan(new PurchaseRequest(userId, planName, username, email)),
                callback
        );
    }
}

