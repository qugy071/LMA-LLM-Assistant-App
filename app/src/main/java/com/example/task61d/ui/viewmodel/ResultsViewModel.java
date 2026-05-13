package com.example.task61d.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.task61d.data.model.LlmResult;
import com.example.task61d.data.model.QuestionResult;
import com.example.task61d.data.model.QuizResult;
import com.example.task61d.data.repository.LlmRepository;
import com.example.task61d.util.Resource;
import com.example.task61d.util.ResultCallback;

public class ResultsViewModel extends ViewModel {

    private final LlmRepository llmRepository = LlmRepository.getInstance();
    private final MutableLiveData<Resource<LlmResult>> explanationState = new MutableLiveData<>(Resource.idle());

    private QuizResult quizResult;
    private QuestionResult lastRequestedResult;

    public LiveData<Resource<LlmResult>> getExplanationState() {
        return explanationState;
    }

    public void setQuizResult(QuizResult quizResult) {
        this.quizResult = quizResult;
    }

    public QuizResult getQuizResult() {
        return quizResult;
    }

    public void explainResult(QuestionResult target) {
        if (target == null) {
            explanationState.setValue(Resource.error("No quiz result is available to explain."));
            return;
        }
        lastRequestedResult = target;
        explanationState.setValue(Resource.loading());
        llmRepository.explainResult(target, new ResultCallback<LlmResult>() {
            @Override
            public void onSuccess(LlmResult data) {
                explanationState.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                explanationState.setValue(Resource.error(message));
            }
        });
    }

    public void retryExplanation() {
        if (lastRequestedResult == null) {
            explanationState.setValue(Resource.error("Select a question explanation first."));
            return;
        }
        explanationState.setValue(Resource.loading());
        llmRepository.explainResult(lastRequestedResult, new ResultCallback<LlmResult>() {
            @Override
            public void onSuccess(LlmResult data) {
                explanationState.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                explanationState.setValue(Resource.error(message));
            }
        });
    }
}
