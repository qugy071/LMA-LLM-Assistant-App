package com.example.task61d.data.model;

public class HistoryItem {

    private String id;
    private String userId;
    private String question;
    private String llmAnswer;
    private String answer;
    private String selectedAnswer;
    private String correctAnswer;
    private Boolean isCorrect;
    private String category;
    private String createdAt;
    private String title;
    private String detail;
    private String badgeText;

    public HistoryItem() {
    }

    public HistoryItem(String title, String detail, String badgeText) {
        this.title = title;
        this.detail = detail;
        this.badgeText = badgeText;
    }

    public HistoryItem(String userId, String question, String llmAnswer, String answer,
                       String selectedAnswer, String correctAnswer, Boolean isCorrect,
                       String category) {
        this.userId = userId;
        this.question = question;
        this.llmAnswer = llmAnswer;
        this.answer = answer;
        this.selectedAnswer = selectedAnswer;
        this.correctAnswer = correctAnswer;
        this.isCorrect = isCorrect;
        this.category = category;
    }

    public String getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public String getQuestion() {
        return question;
    }

    public String getLlmAnswer() {
        return llmAnswer;
    }

    public String getAnswer() {
        return answer;
    }

    public String getSelectedAnswer() {
        return selectedAnswer;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public String getCategory() {
        return category;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public String getTitle() {
        if (hasText(title)) {
            return title;
        }
        if (hasText(question)) {
            return question;
        }
        return "Learning interaction";
    }

    public String getDetail() {
        if (hasText(detail)) {
            return detail;
        }
        if (hasText(llmAnswer)) {
            return llmAnswer;
        }
        if (hasText(answer)) {
            return answer;
        }
        if (hasText(selectedAnswer) || hasText(correctAnswer)) {
            return "Selected: " + safeText(selectedAnswer) + " | Correct: " + safeText(correctAnswer);
        }
        return "";
    }

    public String getBadgeText() {
        if (hasText(badgeText)) {
            return badgeText;
        }
        if (hasText(category)) {
            return category;
        }
        if (isCorrect != null) {
            return isCorrect ? "Correct" : "Review";
        }
        return "History";
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }

    private String safeText(String value) {
        return hasText(value) ? value : "-";
    }
}
