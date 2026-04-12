package com.example.task61d.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.data.model.LessonTopic;
import com.example.task61d.data.model.LlmResult;
import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.data.repository.LearningRepository;
import com.example.task61d.data.repository.LlmRepository;
import com.example.task61d.data.repository.StudentRepository;
import com.example.task61d.util.Resource;
import com.example.task61d.util.ResultCallback;

import java.util.ArrayList;
import java.util.List;

public class DashboardViewModel extends ViewModel {

    private final StudentRepository studentRepository = StudentRepository.getInstance();
    private final LearningRepository learningRepository = LearningRepository.getInstance();
    private final LlmRepository llmRepository = LlmRepository.getInstance();

    private final MutableLiveData<StudentProfile> student = new MutableLiveData<>();
    private final MutableLiveData<List<LessonTopic>> lessons = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<HistoryItem>> historyItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Resource<LlmResult>> llmState = new MutableLiveData<>(Resource.idle());

    private LessonTopic lastLessonRequest;
    private boolean lastRequestWasStudyPlan;

    public LiveData<StudentProfile> getStudent() {
        return student;
    }

    public LiveData<List<LessonTopic>> getLessons() {
        return lessons;
    }

    public LiveData<List<HistoryItem>> getHistoryItems() {
        return historyItems;
    }

    public LiveData<Resource<LlmResult>> getLlmState() {
        return llmState;
    }

    public void loadDashboard() {
        StudentProfile currentStudent = studentRepository.getCurrentStudent();
        student.setValue(currentStudent);
        lessons.setValue(learningRepository.getRecommendedLessonTopics(
                currentStudent != null ? currentStudent.getSelectedInterests() : new ArrayList<>()
        ));
        historyItems.setValue(learningRepository.getHistoryItems());
    }

    public void summarizeLesson(LessonTopic lessonTopic) {
        lastLessonRequest = lessonTopic;
        lastRequestWasStudyPlan = false;
        llmState.setValue(Resource.loading());
        llmRepository.summarizeLesson(lessonTopic.getTitle(), lessonTopic.getDescription(), new ResultCallback<LlmResult>() {
            @Override
            public void onSuccess(LlmResult data) {
                llmState.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                llmState.setValue(Resource.error(message));
            }
        });
    }

    public void generateStudyPlan() {
        StudentProfile currentStudent = studentRepository.getCurrentStudent();
        if (currentStudent == null) {
            llmState.setValue(Resource.error("Student profile is not available."));
            return;
        }
        lastRequestWasStudyPlan = true;
        llmState.setValue(Resource.loading());
        List<String> historyNotes = new ArrayList<>();
        for (HistoryItem item : learningRepository.getHistoryItems()) {
            historyNotes.add(item.getTitle() + ": " + item.getDetail());
        }
        llmRepository.generateStudyPlan(currentStudent, historyNotes, new ResultCallback<LlmResult>() {
            @Override
            public void onSuccess(LlmResult data) {
                llmState.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                llmState.setValue(Resource.error(message));
            }
        });
    }

    public void retryLastRequest() {
        if (lastRequestWasStudyPlan) {
            generateStudyPlan();
        } else if (lastLessonRequest != null) {
            summarizeLesson(lastLessonRequest);
        }
    }
}
