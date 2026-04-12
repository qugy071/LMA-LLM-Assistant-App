package com.example.task61d.data.repository;

import com.example.task61d.data.model.LlmResult;
import com.example.task61d.data.model.QuestionResult;
import com.example.task61d.data.model.QuizQuestion;
import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.data.service.MockLlmService;
import com.example.task61d.util.ResultCallback;

import java.util.List;

public class LlmRepository {

    private static LlmRepository instance;

    private final MockLlmService llmService;

    private LlmRepository() {
        llmService = new MockLlmService();
    }

    public static synchronized LlmRepository getInstance() {
        if (instance == null) {
            instance = new LlmRepository();
        }
        return instance;
    }

    public void summarizeLesson(String lessonTitle, String lessonDescription, ResultCallback<LlmResult> callback) {
        String prompt = "Summarize this lesson for a university student in 3 concise bullet points: "
                + lessonTitle + ". Context: " + lessonDescription;
        String response = "1. Binary Search works only on sorted data and reduces the search area by half each step.\n"
                + "2. Its time complexity is O(log n), so it is much faster than linear search on large sorted lists.\n"
                + "3. Focus on identifying the middle element, updating bounds correctly, and checking edge cases.";
        llmService.executePrompt(prompt, response, false, callback);
    }

    public void generateStudyPlan(StudentProfile student, List<String> historyNotes, ResultCallback<LlmResult> callback) {
        String prompt = "Create a 7-day study plan for " + student.getUsername()
                + " based on these interests: " + student.getSelectedInterests()
                + " and learning history: " + historyNotes;
        String response = "Day 1: Review Binary Search with worked examples for 25 minutes.\n"
                + "Day 2: Revise Linked Lists and sketch insertion/deletion steps.\n"
                + "Day 3: Complete 10 minutes of testing terminology flashcards and 15 minutes of quiz review.\n"
                + "Day 4: Practise one REST API concept map and one endpoint design exercise.\n"
                + "Day 5: Re-attempt algorithm questions you previously found difficult.\n"
                + "Day 6: Teach back one topic aloud to strengthen recall.\n"
                + "Day 7: Take a mixed-topic mini quiz and reflect on weak spots.";
        llmService.executePrompt(prompt, response, true, callback);
    }

    public void generateHint(QuizQuestion question, ResultCallback<LlmResult> callback) {
        String prompt = "Give a short hint for this quiz question without revealing the exact answer: " + question.getPrompt();
        String response = "Think about the condition that lets binary search eliminate half the remaining values after each comparison.";
        llmService.executePrompt(prompt, response, false, callback);
    }

    public void explainResult(QuestionResult questionResult, ResultCallback<LlmResult> callback) {
        String prompt = "Explain why the student's answer was "
                + (questionResult.isCorrect() ? "correct" : "incorrect")
                + " for this question: " + questionResult.getQuestion().getPrompt();
        String response = questionResult.getQuestion().getExplanation()
                + (questionResult.isCorrect()
                ? " Your selection matched the core concept being tested."
                : " Review the key concept and compare it with your selected option before retrying.");
        llmService.executePrompt(prompt, response, false, callback);
    }

    public void resetPromptAttempt(String prompt) {
        llmService.resetAttempt(prompt);
    }
}
