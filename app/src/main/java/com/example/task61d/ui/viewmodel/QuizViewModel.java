package com.example.task61d.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.task61d.data.model.LlmResult;
import com.example.task61d.data.model.QuizQuestion;
import com.example.task61d.data.model.QuizResult;
import com.example.task61d.data.model.QuizSubmission;
import com.example.task61d.data.repository.LlmRepository;
import com.example.task61d.data.repository.QuizRepository;
import com.example.task61d.util.Resource;
import com.example.task61d.util.ResultCallback;
import com.example.task61d.util.SingleLiveEvent;

import java.util.ArrayList;
import java.util.List;

public class QuizViewModel extends ViewModel {

    private final QuizRepository quizRepository = QuizRepository.getInstance();
    private final LlmRepository llmRepository = LlmRepository.getInstance();

    private final MutableLiveData<List<QuizQuestion>> questions = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Resource<LlmResult>> hintState = new MutableLiveData<>(Resource.idle());
    private final MutableLiveData<QuizQuestion> activeQuestion = new MutableLiveData<>();
    private final SingleLiveEvent<String> validationMessage = new SingleLiveEvent<>();
    private final QuizSubmission quizSubmission = new QuizSubmission();

    private QuizQuestion lastHintQuestion;

    public LiveData<List<QuizQuestion>> getQuestions() {
        return questions;
    }

    public LiveData<Resource<LlmResult>> getHintState() {
        return hintState;
    }

    public LiveData<QuizQuestion> getActiveQuestion() {
        return activeQuestion;
    }

    public LiveData<String> getValidationMessage() {
        return validationMessage;
    }

    public void loadQuestions() {
        List<QuizQuestion> loadedQuestions = quizRepository.getQuizQuestions();
        questions.setValue(loadedQuestions);
        if (!loadedQuestions.isEmpty()) {
            activeQuestion.setValue(loadedQuestions.get(0));
        }
    }

    public void updateSelectedAnswer(String questionId, String answerId) {
        quizSubmission.setAnswer(questionId, answerId);
        setActiveQuestion(questionId);
    }

    public void setActiveQuestion(String questionId) {
        List<QuizQuestion> currentQuestions = questions.getValue();
        if (currentQuestions == null) {
            return;
        }
        for (QuizQuestion question : currentQuestions) {
            if (question.getId().equals(questionId)) {
                activeQuestion.setValue(question);
                return;
            }
        }
    }

    public void requestHintForActiveQuestion() {
        QuizQuestion currentQuestion = activeQuestion.getValue();
        if (currentQuestion == null) {
            hintState.setValue(Resource.error("No quiz questions are available."));
            return;
        }
        lastHintQuestion = currentQuestion;
        hintState.setValue(Resource.loading());
        llmRepository.generateHint(lastHintQuestion, new ResultCallback<LlmResult>() {
            @Override
            public void onSuccess(LlmResult data) {
                hintState.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                hintState.setValue(Resource.error(message));
            }
        });
    }

    public void retryHint() {
        if (lastHintQuestion != null) {
            hintState.setValue(Resource.loading());
            llmRepository.generateHint(lastHintQuestion, new ResultCallback<LlmResult>() {
                @Override
                public void onSuccess(LlmResult data) {
                    hintState.setValue(Resource.success(data));
                }

                @Override
                public void onError(String message) {
                    hintState.setValue(Resource.error(message));
                }
            });
        }
    }

    public QuizResult submitQuiz() {
        List<QuizQuestion> currentQuestions = questions.getValue();
        if (currentQuestions == null || currentQuestions.isEmpty()) {
            validationMessage.setValue("Quiz questions are unavailable.");
            return null;
        }

        for (QuizQuestion question : currentQuestions) {
            if (quizSubmission.getAnswer(question.getId()) == null) {
                validationMessage.setValue("Please answer every question before submitting.");
                return null;
            }
        }

        return quizRepository.submitQuiz(currentQuestions, quizSubmission);
    }
}
