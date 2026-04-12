package com.example.task61d.data.service;

import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.data.model.LessonTopic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DummyLearningService {

    public List<LessonTopic> getLessonTopics() {
        List<LessonTopic> topics = new ArrayList<>();
        topics.add(new LessonTopic(
                "binary_search",
                "Binary Search",
                "Learn how divide-and-conquer search works on sorted arrays, when to use it, and how to reason about time complexity.",
                "Intermediate",
                18
        ));
        topics.add(new LessonTopic(
                "linked_lists",
                "Linked Lists",
                "Review node structure, traversal, insertions, and why linked lists trade memory locality for flexible updates.",
                "Beginner",
                14
        ));
        topics.add(new LessonTopic(
                "testing_basics",
                "Software Testing Basics",
                "Understand unit, integration, and regression testing with examples that connect to real development practice.",
                "Beginner",
                12
        ));
        topics.add(new LessonTopic(
                "rest_api",
                "REST API Fundamentals",
                "Explore resources, endpoints, HTTP methods, and why predictable API design helps frontend and backend teams work together.",
                "Intermediate",
                16
        ));
        topics.add(new LessonTopic(
                "oop",
                "Object-Oriented Programming",
                "Refresh classes, encapsulation, inheritance, and polymorphism using practical design examples.",
                "Beginner",
                15
        ));
        return topics;
    }

    public List<LessonTopic> getRecommendedLessonTopics(List<String> selectedInterests) {
        List<LessonTopic> topics = new ArrayList<>(getLessonTopics());
        if (selectedInterests == null || selectedInterests.isEmpty()) {
            return topics;
        }

        Map<String, List<String>> lessonInterestMap = new HashMap<>();
        lessonInterestMap.put("binary_search", asList("Algorithms", "Data Structures", "AI Basics"));
        lessonInterestMap.put("linked_lists", asList("Data Structures", "Algorithms", "Mobile Development"));
        lessonInterestMap.put("testing_basics", asList("Testing", "Software Design", "Web Development"));
        lessonInterestMap.put("rest_api", asList("Web Development", "Databases", "Mobile Development"));
        lessonInterestMap.put("oop", asList("Software Design", "Mobile Development", "AI Basics"));

        Collections.sort(topics, Comparator.comparingInt(
                topic -> -calculateMatchScore(lessonInterestMap.get(topic.getId()), selectedInterests)
        ));
        return topics;
    }

    public List<HistoryItem> getLearningHistory() {
        List<HistoryItem> items = new ArrayList<>();
        items.add(new HistoryItem(
                "Completed 2 quizzes this week",
                "You scored best in Web Development but still need more repetition in Algorithms.",
                "Weekly"
        ));
        items.add(new HistoryItem(
                "Recently studied Linked Lists and Testing",
                "Your review streak suggests short revision sessions are working well.",
                "Recent"
        ));
        items.add(new HistoryItem(
                "Strongest area: Web Development",
                "Consider pairing it with REST API practice to strengthen system-level understanding.",
                "Strength"
        ));
        return items;
    }

    private int calculateMatchScore(List<String> topicTags, List<String> selectedInterests) {
        int score = 0;
        if (topicTags == null) {
            return score;
        }
        for (String interest : selectedInterests) {
            if (topicTags.contains(interest)) {
                score += 2;
            }
        }
        return score;
    }

    private List<String> asList(String... values) {
        List<String> items = new ArrayList<>();
        Collections.addAll(items, values);
        return items;
    }
}
