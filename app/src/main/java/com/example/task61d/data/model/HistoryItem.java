package com.example.task61d.data.model;

public class HistoryItem {

    private final String title;
    private final String detail;
    private final String badgeText;

    public HistoryItem(String title, String detail, String badgeText) {
        this.title = title;
        this.detail = detail;
        this.badgeText = badgeText;
    }

    public String getTitle() {
        return title;
    }

    public String getDetail() {
        return detail;
    }

    public String getBadgeText() {
        return badgeText;
    }
}
