package com.example.task61d.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class QuizResult implements Serializable {

    private final int score;
    private final int totalQuestions;
    private final List<QuestionResult> questionResults;

    public QuizResult(int score, int totalQuestions, List<QuestionResult> questionResults) {
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.questionResults = new ArrayList<>(questionResults);
    }

    public int getScore() {
        return score;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public List<QuestionResult> getQuestionResults() {
        return new ArrayList<>(questionResults);
    }
}
