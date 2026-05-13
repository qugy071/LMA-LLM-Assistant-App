package com.example.task61d.data.model;

import java.io.Serializable;

public class AnswerOption implements Serializable {

    private final String id;
    private final String text;

    public AnswerOption(String id, String text) {
        this.id = id;
        this.text = text;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }
}
