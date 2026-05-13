package com.example.task61d.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.task61d.data.model.HistoryItem;
import com.example.task61d.data.model.HistoryListResponse;
import com.example.task61d.data.model.SaveHistoryResponse;
import com.example.task61d.data.repository.HistoryRepository;
import com.example.task61d.util.Resource;
import com.example.task61d.util.ResultCallback;

import java.util.ArrayList;
import java.util.List;

public class HistoryViewModel extends ViewModel {

    private final HistoryRepository historyRepository = HistoryRepository.getInstance();
    private final MutableLiveData<Resource<List<HistoryItem>>> historyState =
            new MutableLiveData<>(Resource.idle());
    private final MutableLiveData<Resource<HistoryItem>> saveHistoryState =
            new MutableLiveData<>(Resource.idle());

    public LiveData<Resource<List<HistoryItem>>> getHistoryState() {
        return historyState;
    }

    public LiveData<Resource<HistoryItem>> getSaveHistoryState() {
        return saveHistoryState;
    }

    public void loadHistory(String userId) {
        historyState.setValue(Resource.loading());
        historyRepository.getHistory(userId, new ResultCallback<HistoryListResponse>() {
            @Override
            public void onSuccess(HistoryListResponse data) {
                historyState.setValue(Resource.success(data == null ? new ArrayList<>() : data.getHistory()));
            }

            @Override
            public void onError(String message) {
                historyState.setValue(Resource.error(message));
            }
        });
    }

    public void saveHistory(HistoryItem historyItem) {
        saveHistoryState.setValue(Resource.loading());
        historyRepository.saveHistory(historyItem, new ResultCallback<SaveHistoryResponse>() {
            @Override
            public void onSuccess(SaveHistoryResponse data) {
                saveHistoryState.setValue(Resource.success(data == null ? null : data.getHistory()));
            }

            @Override
            public void onError(String message) {
                saveHistoryState.setValue(Resource.error(message));
            }
        });
    }
}

