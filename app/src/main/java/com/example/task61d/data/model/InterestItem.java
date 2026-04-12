package com.example.task61d.data.model;

public class InterestItem {

    private final String title;
    private boolean selected;

    public InterestItem(String title, boolean selected) {
        this.title = title;
        this.selected = selected;
    }

    public String getTitle() {
        return title;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }
}
