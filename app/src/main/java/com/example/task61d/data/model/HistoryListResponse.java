package com.example.task61d.data.model;

import java.util.ArrayList;
import java.util.List;

public class HistoryListResponse {

    private String userId;
    private int count;
    private List<HistoryItem> history;

    public String getUserId() {
        return userId;
    }

    public int getCount() {
        return count;
    }

    public List<HistoryItem> getHistory() {
        return history == null ? new ArrayList<>() : new ArrayList<>(history);
    }
}

