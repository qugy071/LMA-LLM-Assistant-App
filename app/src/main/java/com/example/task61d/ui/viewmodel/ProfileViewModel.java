package com.example.task61d.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.task61d.data.model.ProfileResponse;
import com.example.task61d.data.model.ProfileStats;
import com.example.task61d.data.model.PublicProfileResponse;
import com.example.task61d.data.model.PublicProfileShareResponse;
import com.example.task61d.data.repository.ProfileRepository;
import com.example.task61d.util.Resource;
import com.example.task61d.util.ResultCallback;

public class ProfileViewModel extends ViewModel {

    private final ProfileRepository profileRepository = ProfileRepository.getInstance();
    private final MutableLiveData<Resource<ProfileStats>> profileState =
            new MutableLiveData<>(Resource.idle());
    private final MutableLiveData<Resource<PublicProfileShareResponse>> shareProfileState =
            new MutableLiveData<>(Resource.idle());
    private final MutableLiveData<Resource<ProfileStats>> publicProfileState =
            new MutableLiveData<>(Resource.idle());

    public LiveData<Resource<ProfileStats>> getProfileState() {
        return profileState;
    }

    public LiveData<Resource<PublicProfileShareResponse>> getShareProfileState() {
        return shareProfileState;
    }

    public LiveData<Resource<ProfileStats>> getPublicProfileState() {
        return publicProfileState;
    }

    public void loadProfile(String userId) {
        profileState.setValue(Resource.loading());
        profileRepository.getProfile(userId, new ResultCallback<ProfileResponse>() {
            @Override
            public void onSuccess(ProfileResponse data) {
                profileState.setValue(Resource.success(data == null ? null : data.getProfile()));
            }

            @Override
            public void onError(String message) {
                profileState.setValue(Resource.error(message));
            }
        });
    }

    public void createOrGetShareProfile(String userId, String username) {
        shareProfileState.setValue(Resource.loading());
        profileRepository.createOrGetShareProfile(userId, username, new ResultCallback<PublicProfileShareResponse>() {
            @Override
            public void onSuccess(PublicProfileShareResponse data) {
                shareProfileState.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                shareProfileState.setValue(Resource.error(message));
            }
        });
    }

    public void loadPublicProfile(String shareToken) {
        publicProfileState.setValue(Resource.loading());
        profileRepository.getPublicProfile(shareToken, new ResultCallback<PublicProfileResponse>() {
            @Override
            public void onSuccess(PublicProfileResponse data) {
                publicProfileState.setValue(Resource.success(data == null ? null : data.getPublicProfileData()));
            }

            @Override
            public void onError(String message) {
                publicProfileState.setValue(Resource.error(message));
            }
        });
    }
}

