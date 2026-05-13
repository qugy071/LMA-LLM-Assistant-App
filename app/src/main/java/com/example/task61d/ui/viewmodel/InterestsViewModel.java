package com.example.task61d.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.task61d.data.model.InterestItem;
import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.data.repository.StudentRepository;
import com.example.task61d.util.Constants;

import java.util.ArrayList;
import java.util.List;

public class InterestsViewModel extends ViewModel {

    private final StudentRepository studentRepository = StudentRepository.getInstance();
    private final MutableLiveData<List<InterestItem>> interests = new MutableLiveData<>(new ArrayList<>());

    public LiveData<List<InterestItem>> getInterests() {
        return interests;
    }

    public void loadInterests() {
        StudentProfile student = studentRepository.getCurrentStudent();
        List<String> selected = student != null ? student.getSelectedInterests() : new ArrayList<>();
        List<InterestItem> items = new ArrayList<>();
        for (String interest : Constants.AVAILABLE_INTERESTS) {
            items.add(new InterestItem(interest, selected.contains(interest)));
        }
        interests.setValue(items);
    }

    public void toggleInterest(int position) {
        List<InterestItem> currentItems = interests.getValue();
        if (currentItems == null || position < 0 || position >= currentItems.size()) {
            return;
        }
        currentItems.get(position).setSelected(!currentItems.get(position).isSelected());
        interests.setValue(new ArrayList<>(currentItems));
    }

    public List<String> getSelectedInterestTitles() {
        List<String> selected = new ArrayList<>();
        List<InterestItem> currentItems = interests.getValue();
        if (currentItems == null) {
            return selected;
        }
        for (InterestItem item : currentItems) {
            if (item.isSelected()) {
                selected.add(item.getTitle());
            }
        }
        return selected;
    }

    public void saveSelectedInterests() {
        studentRepository.saveInterests(getSelectedInterestTitles());
    }
}
