package com.example.task61d.data.service;

import android.os.Handler;
import android.os.Looper;

import com.example.task61d.data.model.LlmResult;
import com.example.task61d.util.ResultCallback;

import java.util.HashMap;
import java.util.Map;

public class MockLlmService {

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Map<String, Integer> requestAttempts = new HashMap<>();

    public void executePrompt(String prompt, String response, boolean failFirstAttempt,
                              ResultCallback<LlmResult> callback) {
        int attempts = requestAttempts.containsKey(prompt) ? requestAttempts.get(prompt) : 0;
        requestAttempts.put(prompt, attempts + 1);

        handler.postDelayed(() -> {
            if (failFirstAttempt && attempts == 0) {
                callback.onError("Mock LLM service timed out while preparing the learning response. Please retry.");
            } else {
                callback.onSuccess(new LlmResult(prompt, response));
            }
        }, 1300L);
    }

    public void resetAttempt(String prompt) {
        requestAttempts.remove(prompt);
    }
}
