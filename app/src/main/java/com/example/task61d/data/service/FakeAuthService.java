package com.example.task61d.data.service;

import android.os.Handler;
import android.os.Looper;

import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.util.Constants;
import com.example.task61d.util.ResultCallback;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FakeAuthService {

    private static final Map<String, DemoAccount> DEMO_ACCOUNTS = new HashMap<>();

    static {
        DEMO_ACCOUNTS.put("student", new DemoAccount(
                Constants.DEFAULT_PASSWORD,
                new StudentProfile(
                        "student",
                        "student@example.com",
                        "0412 345 678",
                        new ArrayList<>()
                )
        ));
    }

    private final Handler handler = new Handler(Looper.getMainLooper());

    public void login(String username, String password, ResultCallback<StudentProfile> callback) {
        handler.postDelayed(() -> {
            String normalizedUsername = username.trim().toLowerCase();
            DemoAccount account = DEMO_ACCOUNTS.get(normalizedUsername);
            if (account != null && account.password.equals(password)) {
                StudentProfile profile = account.profile;
                callback.onSuccess(new StudentProfile(
                        profile.getUsername(),
                        profile.getEmail(),
                        profile.getPhoneNumber(),
                        profile.getSelectedInterests()
                ));
            } else {
                callback.onError("Invalid username or password. Try student / student123.");
            }
        }, 900L);
    }

    public void register(String username, String email, String phoneNumber, String password,
                         ResultCallback<StudentProfile> callback) {
        handler.postDelayed(() -> {
            String normalizedUsername = username.trim().toLowerCase();
            if (DEMO_ACCOUNTS.containsKey(normalizedUsername)) {
                callback.onError("That username is already taken. Please choose another one.");
                return;
            }

            StudentProfile studentProfile = new StudentProfile(
                    username.trim(),
                    email.trim(),
                    phoneNumber.trim(),
                    Arrays.asList()
            );
            DEMO_ACCOUNTS.put(normalizedUsername, new DemoAccount(password, studentProfile));
            callback.onSuccess(new StudentProfile(
                    studentProfile.getUsername(),
                    studentProfile.getEmail(),
                    studentProfile.getPhoneNumber(),
                    studentProfile.getSelectedInterests()
            ));
        }, 900L);
    }

    public void updateStudentInterests(String username, List<String> selectedInterests) {
        DemoAccount account = DEMO_ACCOUNTS.get(username.trim().toLowerCase());
        if (account != null) {
            account.profile.setSelectedInterests(selectedInterests);
        }
    }

    private static class DemoAccount {
        private final String password;
        private final StudentProfile profile;

        private DemoAccount(String password, StudentProfile profile) {
            this.password = password;
            this.profile = profile;
        }
    }
}
