package com.example.task61d.data.local;

import com.example.task61d.data.model.QuizResult;
import com.example.task61d.data.model.StudentProfile;

import java.util.ArrayList;
import java.util.List;

public class InMemorySessionStore {

    private static InMemorySessionStore instance;

    private StudentProfile currentStudent;
    private final List<QuizResult> quizHistory = new ArrayList<>();

    private InMemorySessionStore() {
    }

    public static synchronized InMemorySessionStore getInstance() {
        if (instance == null) {
            instance = new InMemorySessionStore();
        }
        return instance;
    }

    public StudentProfile getCurrentStudent() {
        return currentStudent;
    }

    public void setCurrentStudent(StudentProfile currentStudent) {
        this.currentStudent = currentStudent;
    }

    public List<QuizResult> getQuizHistory() {
        return new ArrayList<>(quizHistory);
    }

    public void addQuizResult(QuizResult result) {
        quizHistory.add(0, result);
    }

    public void clearQuizHistory() {
        quizHistory.clear();
    }
}
