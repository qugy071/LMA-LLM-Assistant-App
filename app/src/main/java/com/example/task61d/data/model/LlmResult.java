package com.example.task61d.data.model;

public class LlmResult {

    private final String prompt;
    private final String response;

    public LlmResult(String prompt, String response) {
        this.prompt = prompt;
        this.response = response;
    }

    public String getPrompt() {
        return prompt;
    }

    public String getResponse() {
        return response;
    }
}
