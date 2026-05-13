package com.example.task61d.data.repository;

import android.util.Log;

import com.example.task61d.data.local.InMemorySessionStore;
import com.example.task61d.data.model.AnswerOption;
import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.data.model.QuestionResult;
import com.example.task61d.data.model.QuizQuestion;
import com.example.task61d.data.model.QuizResult;
import com.example.task61d.data.model.QuizSubmission;
import com.example.task61d.data.model.SaveHistoryResponse;
import com.example.task61d.data.service.DummyQuizService;
import com.example.task61d.util.ResultCallback;

import java.util.List;

public class QuizRepository {

    private static final String TAG = "QuizRepository";
    private static QuizRepository instance;

    private final DummyQuizService quizService;
    private final InMemorySessionStore sessionStore;
    private final HistoryRepository historyRepository;

    private QuizRepository() {
        quizService = new DummyQuizService();
        sessionStore = InMemorySessionStore.getInstance();
        historyRepository = HistoryRepository.getInstance();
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
        saveQuizResultToBackend(result);
        return result;
    }

    private void saveQuizResultToBackend(QuizResult result) {
        if (sessionStore.getCurrentStudent() == null || result == null) {
            return;
        }

        String userId = sessionStore.getCurrentStudent().getUsername();
        for (QuestionResult questionResult : result.getQuestionResults()) {
            QuizQuestion question = questionResult.getQuestion();
            HistoryItem historyItem = new HistoryItem(
                    userId,
                    question.getPrompt(),
                    question.getExplanation(),
                    "",
                    findOptionText(question, questionResult.getSelectedOptionId()),
                    findOptionText(question, question.getCorrectOptionId()),
                    questionResult.isCorrect(),
                    question.getTopic()
            );

            historyRepository.saveHistory(historyItem, new ResultCallback<SaveHistoryResponse>() {
                @Override
                public void onSuccess(SaveHistoryResponse data) {
                    Log.d(TAG, "Saved quiz history to backend.");
                }

                @Override
                public void onError(String message) {
                    Log.w(TAG, "Quiz history could not be saved: " + message);
                }
            });
        }
    }

    private String findOptionText(QuizQuestion question, String optionId) {
        if (question == null || optionId == null) {
            return "";
        }

        for (AnswerOption option : question.getOptions()) {
            if (optionId.equals(option.getId())) {
                return option.getText();
            }
        }
        return optionId;
    }
}
