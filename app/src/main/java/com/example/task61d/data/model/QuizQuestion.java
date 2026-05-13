package com.example.task61d.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class QuizQuestion implements Serializable {

    private final String id;
    private final String topic;
    private final String prompt;
    private final List<AnswerOption> options;
    private final String correctOptionId;
    private final String explanation;

    public QuizQuestion(String id, String topic, String prompt, List<AnswerOption> options,
                        String correctOptionId, String explanation) {
        this.id = id;
        this.topic = topic;
        this.prompt = prompt;
        this.options = new ArrayList<>(options);
        this.correctOptionId = correctOptionId;
        this.explanation = explanation;
    }

    public String getId() {
        return id;
    }

    public String getTopic() {
        return topic;
    }

    public String getPrompt() {
        return prompt;
    }

    public List<AnswerOption> getOptions() {
        return new ArrayList<>(options);
    }

    public String getCorrectOptionId() {
        return correctOptionId;
    }

    public String getExplanation() {
        return explanation;
    }
}
