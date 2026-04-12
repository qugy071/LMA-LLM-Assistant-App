package com.example.task61d.data.model;

import java.io.Serializable;

public class QuestionResult implements Serializable {

    private final QuizQuestion question;
    private final String selectedOptionId;
    private final boolean correct;

    public QuestionResult(QuizQuestion question, String selectedOptionId, boolean correct) {
        this.question = question;
        this.selectedOptionId = selectedOptionId;
        this.correct = correct;
    }

    public QuizQuestion getQuestion() {
        return question;
    }

    public String getSelectedOptionId() {
        return selectedOptionId;
    }

    public boolean isCorrect() {
        return correct;
    }
}
