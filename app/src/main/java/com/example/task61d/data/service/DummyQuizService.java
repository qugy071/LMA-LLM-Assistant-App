package com.example.task61d.data.service;

import com.example.task61d.data.model.AnswerOption;
import com.example.task61d.data.model.QuestionResult;
import com.example.task61d.data.model.QuizQuestion;
import com.example.task61d.data.model.QuizResult;
import com.example.task61d.data.model.QuizSubmission;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DummyQuizService {

    public List<QuizQuestion> getQuizQuestions(List<String> selectedInterests) {
        List<QuizQuestion> questions = buildQuestionPool();
        int interestCount = selectedInterests == null ? 0 : selectedInterests.size();
        int targetCount = Math.max(3, interestCount);

        Map<String, List<String>> questionInterestMap = new HashMap<>();
        questionInterestMap.put("q1", Arrays.asList("Algorithms", "Data Structures", "AI Basics"));
        questionInterestMap.put("q2", Arrays.asList("Data Structures", "Algorithms", "Mobile Development"));
        questionInterestMap.put("q3", Arrays.asList("Testing", "Software Design", "Web Development"));
        questionInterestMap.put("q4", Arrays.asList("Web Development", "Databases", "Mobile Development"));
        questionInterestMap.put("q5", Arrays.asList("Software Design", "Mobile Development", "AI Basics"));
        questionInterestMap.put("q6", Arrays.asList("Databases", "Web Development", "Software Design"));
        questionInterestMap.put("q7", Arrays.asList("Testing", "Software Design", "Mobile Development"));
        questionInterestMap.put("q8", Arrays.asList("AI Basics", "Algorithms", "Software Design"));

        Collections.sort(questions, Comparator.comparingInt(
                question -> -calculateMatchScore(questionInterestMap.get(question.getId()), selectedInterests)
        ));

        int safeCount = Math.min(targetCount, questions.size());
        return new ArrayList<>(questions.subList(0, safeCount));
    }

    private List<QuizQuestion> buildQuestionPool() {
        List<QuizQuestion> questions = new ArrayList<>();

        questions.add(new QuizQuestion(
                "q1",
                "Binary Search",
                "What must be true before binary search can be used correctly?",
                Arrays.asList(
                        new AnswerOption("a", "The array must be sorted"),
                        new AnswerOption("b", "The array must contain unique values"),
                        new AnswerOption("c", "The array must be reversed"),
                        new AnswerOption("d", "The array must have an even number of items")
                ),
                "a",
                "Binary search depends on sorted order so it can safely discard half of the search space each step."
        ));

        questions.add(new QuizQuestion(
                "q2",
                "Linked Lists",
                "Which linked list operation is usually more efficient than inserting at the front of an array?",
                Arrays.asList(
                        new AnswerOption("a", "Traversing to the last node"),
                        new AnswerOption("b", "Inserting a new head node"),
                        new AnswerOption("c", "Accessing the middle element"),
                        new AnswerOption("d", "Binary searching the list")
                ),
                "b",
                "A linked list can insert a new head node in constant time by redirecting one reference."
        ));

        questions.add(new QuizQuestion(
                "q3",
                "Software Testing Basics",
                "What is the main goal of regression testing?",
                Arrays.asList(
                        new AnswerOption("a", "To test only the user interface"),
                        new AnswerOption("b", "To verify new changes did not break existing features"),
                        new AnswerOption("c", "To compare two programming languages"),
                        new AnswerOption("d", "To replace unit tests with manual checks")
                ),
                "b",
                "Regression testing protects previously working behaviour after code changes, fixes, or new features."
        ));

        questions.add(new QuizQuestion(
                "q4",
                "REST API Fundamentals",
                "Which HTTP method is most appropriate when creating a new resource on a server?",
                Arrays.asList(
                        new AnswerOption("a", "GET"),
                        new AnswerOption("b", "POST"),
                        new AnswerOption("c", "DELETE"),
                        new AnswerOption("d", "HEAD")
                ),
                "b",
                "POST is commonly used to create a new resource because it submits data for server-side processing."
        ));

        questions.add(new QuizQuestion(
                "q5",
                "Object-Oriented Programming",
                "Which principle focuses on hiding internal state and exposing behaviour through methods?",
                Arrays.asList(
                        new AnswerOption("a", "Inheritance"),
                        new AnswerOption("b", "Encapsulation"),
                        new AnswerOption("c", "Polymorphism"),
                        new AnswerOption("d", "Recursion")
                ),
                "b",
                "Encapsulation protects object state by restricting direct access and using methods to control interaction."
        ));

        questions.add(new QuizQuestion(
                "q6",
                "Databases",
                "What is the main purpose of a primary key in a database table?",
                Arrays.asList(
                        new AnswerOption("a", "To store duplicate values for faster joins"),
                        new AnswerOption("b", "To uniquely identify each row"),
                        new AnswerOption("c", "To replace all foreign keys"),
                        new AnswerOption("d", "To sort records alphabetically")
                ),
                "b",
                "A primary key ensures each row can be uniquely identified, which supports integrity and relationships."
        ));

        questions.add(new QuizQuestion(
                "q7",
                "Software Design",
                "Why are low-coupling components generally preferred in software design?",
                Arrays.asList(
                        new AnswerOption("a", "They make every class depend on many others"),
                        new AnswerOption("b", "They reduce the impact of changes between components"),
                        new AnswerOption("c", "They eliminate the need for testing"),
                        new AnswerOption("d", "They only work for mobile apps")
                ),
                "b",
                "Low coupling reduces ripple effects when one component changes, making maintenance and testing easier."
        ));

        questions.add(new QuizQuestion(
                "q8",
                "AI Basics",
                "In supervised learning, what does the model learn from?",
                Arrays.asList(
                        new AnswerOption("a", "Only random noise"),
                        new AnswerOption("b", "Labelled examples with input-output pairs"),
                        new AnswerOption("c", "Data with no structure at all"),
                        new AnswerOption("d", "Manual UI testing sessions")
                ),
                "b",
                "Supervised learning uses labelled data so the model can learn how inputs map to known outputs."
        ));

        return questions;
    }

    private int calculateMatchScore(List<String> questionTags, List<String> selectedInterests) {
        if (questionTags == null || selectedInterests == null) {
            return 0;
        }
        int score = 0;
        for (String interest : selectedInterests) {
            if (questionTags.contains(interest)) {
                score += 2;
            }
        }
        return score;
    }

    public QuizResult gradeQuiz(List<QuizQuestion> questions, QuizSubmission submission) {
        int score = 0;
        List<QuestionResult> results = new ArrayList<>();

        for (QuizQuestion question : questions) {
            String selectedOptionId = submission.getAnswer(question.getId());
            boolean isCorrect = question.getCorrectOptionId().equals(selectedOptionId);
            if (isCorrect) {
                score++;
            }
            results.add(new QuestionResult(question, selectedOptionId, isCorrect));
        }

        return new QuizResult(score, questions.size(), results);
    }
}
