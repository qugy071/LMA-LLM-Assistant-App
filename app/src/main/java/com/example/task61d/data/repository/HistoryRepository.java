package com.example.task61d.data.repository;

import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.data.model.HistoryListResponse;
import com.example.task61d.data.model.SaveHistoryResponse;
import com.example.task61d.data.remote.ApiClient;
import com.example.task61d.data.remote.LearningAssistantApi;
import com.example.task61d.data.remote.RemoteResultHandler;
import com.example.task61d.util.ResultCallback;

public class HistoryRepository {

    private static HistoryRepository instance;
    private final LearningAssistantApi api;

    private HistoryRepository() {
        api = ApiClient.getLearningAssistantApi();
    }

    public static synchronized HistoryRepository getInstance() {
        if (instance == null) {
            instance = new HistoryRepository();
        }
        return instance;
    }

    public void saveHistory(HistoryItem historyItem, ResultCallback<SaveHistoryResponse> callback) {
        RemoteResultHandler.enqueue(api.saveHistory(historyItem), callback);
    }

    public void getHistory(String userId, ResultCallback<HistoryListResponse> callback) {
        RemoteResultHandler.enqueue(api.getHistory(userId), callback);
    }
}

