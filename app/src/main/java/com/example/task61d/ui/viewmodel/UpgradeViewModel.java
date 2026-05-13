package com.example.task61d.ui.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.task61d.data.model.ProfileResponse;
import com.example.task61d.data.model.ProfileStats;
import com.example.task61d.data.model.PurchaseResponse;
import com.example.task61d.data.repository.ProfileRepository;
import com.example.task61d.data.repository.PurchaseRepository;
import com.example.task61d.util.Resource;
import com.example.task61d.util.ResultCallback;

public class UpgradeViewModel extends ViewModel {

    private final PurchaseRepository purchaseRepository = PurchaseRepository.getInstance();
    private final ProfileRepository profileRepository = ProfileRepository.getInstance();
    private final MutableLiveData<Resource<ProfileStats>> profileState =
            new MutableLiveData<>(Resource.idle());
    private final MutableLiveData<Resource<PurchaseResponse>> purchaseState =
            new MutableLiveData<>(Resource.idle());

    public LiveData<Resource<ProfileStats>> getProfileState() {
        return profileState;
    }

    public LiveData<Resource<PurchaseResponse>> getPurchaseState() {
        return purchaseState;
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

    public void purchasePlan(String userId, String planName, String username, String email) {
        purchaseState.setValue(Resource.loading());
        purchaseRepository.purchasePlan(userId, planName, username, email, new ResultCallback<PurchaseResponse>() {
            @Override
            public void onSuccess(PurchaseResponse data) {
                purchaseState.setValue(Resource.success(data));
            }

            @Override
            public void onError(String message) {
                purchaseState.setValue(Resource.error(message));
            }
        });
    }
}
