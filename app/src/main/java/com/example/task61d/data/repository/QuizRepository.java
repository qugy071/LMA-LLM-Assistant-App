package com.example.task61d.data.repository;

import com.example.task61d.data.local.InMemorySessionStore;
import com.example.task61d.data.model.QuizQuestion;
import com.example.task61d.data.model.QuizResult;
import com.example.task61d.data.model.QuizSubmission;
import com.example.task61d.data.service.DummyQuizService;

import java.util.List;

public class QuizRepository {

    private static QuizRepository instance;

    private final DummyQuizService quizService;
    private final InMemorySessionStore sessionStore;

    private QuizRepository() {
        quizService = new DummyQuizService();
        sessionStore = InMemorySessionStore.getInstance();
    }

    public static synchronized QuizRepository getInstance() {
        if (instance == null) {
            instance = new QuizRepository();
        }
        return instance;
    }

    public List<QuizQuestion> getQuizQuestions() {
        if (sessionStore.getCurrentStudent() == null) {
            return quizService.getQuizQuestions(new java.util.ArrayList<>());
        }
        return quizService.getQuizQuestions(sessionStore.getCurrentStudent().getSelectedInterests());
    }

    public QuizResult submitQuiz(List<QuizQuestion> questions, QuizSubmission submission) {
        QuizResult result = quizService.gradeQuiz(questions, submission);
        sessionStore.addQuizResult(result);
        return result;
    }
}
