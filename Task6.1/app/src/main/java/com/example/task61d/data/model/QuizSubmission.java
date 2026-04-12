package com.example.task61d.data.model;

import java.util.HashMap;
import java.util.Map;

public class QuizSubmission {

    private final Map<String, String> selectedAnswers = new HashMap<>();

    public void setAnswer(String questionId, String answerId) {
        selectedAnswers.put(questionId, answerId);
    }

    public String getAnswer(String questionId) {
        return selectedAnswers.get(questionId);
    }

    public Map<String, String> getSelectedAnswers() {
        return new HashMap<>(selectedAnswers);
    }
}
