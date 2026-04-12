package com.example.task61d.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.data.repository.AuthRepository;
import com.example.task61d.util.Resource;
import com.example.task61d.util.ResultCallback;

public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository = AuthRepository.getInstance();
    private final MutableLiveData<Resource<StudentProfile>> authState = new MutableLiveData<>(Resource.idle());

    public LiveData<Resource<StudentProfile>> getAuthState() {
        return authState;
    }

    public void login(String username, String password) {
        authState.setValue(Resource.loading());
        authRepository.login(username, password, new ResultCallback<StudentProfile>() {
            @Override
            public void onSuccess(StudentProfile data) {
                authState.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                authState.setValue(Resource.error(message));
            }
        });
    }

    public void register(String username, String email, String phoneNumber, String password) {
        authState.setValue(Resource.loading());
        authRepository.register(username, email, phoneNumber, password, new ResultCallback<StudentProfile>() {
            @Override
            public void onSuccess(StudentProfile data) {
                authState.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                authState.setValue(Resource.error(message));
            }
        });
    }

    public void resetState() {
        authState.setValue(Resource.idle());
    }
}
