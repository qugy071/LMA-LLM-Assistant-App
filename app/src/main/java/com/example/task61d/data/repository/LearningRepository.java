package com.example.task61d.data.repository;

import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.data.model.LessonTopic;
import com.example.task61d.data.service.DummyLearningService;

import java.util.List;

public class LearningRepository {

    private static LearningRepository instance;
    private final DummyLearningService learningService;

    private LearningRepository() {
        learningService = new DummyLearningService();
    }

    public static synchronized LearningRepository getInstance() {
        if (instance == null) {
            instance = new LearningRepository();
        }
        return instance;
    }

    public List<LessonTopic> getLessonTopics() {
        return learningService.getLessonTopics();
    }

    public List<LessonTopic> getRecommendedLessonTopics(List<String> selectedInterests) {
        return learningService.getRecommendedLessonTopics(selectedInterests);
    }

    public List<HistoryItem> getHistoryItems() {
        return learningService.getLearningHistory();
    }
}
