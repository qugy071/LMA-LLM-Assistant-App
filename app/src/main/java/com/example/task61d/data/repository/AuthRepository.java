package com.example.task61d.data.repository;

import android.os.Handler;
import android.os.Looper;

import com.example.task61d.LearningAssistantApp;
import com.example.task61d.data.local.InMemorySessionStore;
import com.example.task61d.data.local.room.AppDatabase;
import com.example.task61d.data.local.room.UserDao;
import com.example.task61d.data.local.room.UserEntity;
import com.example.task61d.data.model.StudentProfile;
import com.example.task61d.util.ResultCallback;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class AuthRepository {

    private static AuthRepository instance;

    private final InMemorySessionStore sessionStore;
    private final UserDao userDao;
    private final Handler mainHandler;

    private AuthRepository() {
        sessionStore = InMemorySessionStore.getInstance();
        userDao = AppDatabase.getInstance(LearningAssistantApp.getAppContext()).userDao();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized AuthRepository getInstance() {
        if (instance == null) {
            instance = new AuthRepository();
        }
        return instance;
    }

    public void login(String username, String password, ResultCallback<StudentProfile> callback) {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            String normalizedUsername = username.trim().toLowerCase();
            UserEntity userEntity = userDao.getUserByNormalizedUsername(normalizedUsername);

            mainHandler.postDelayed(() -> {
                if (userEntity != null && userEntity.getPassword().equals(password)) {
                    StudentProfile studentProfile = mapToStudentProfile(userEntity);
                    sessionStore.setCurrentStudent(studentProfile);
                    callback.onSuccess(studentProfile);
                } else {
                    callback.onError("Invalid username or password. Try student / student123.");
                }
            }, 900L);
        });
    }

    public void register(String username, String email, String phoneNumber, String password,
                         ResultCallback<StudentProfile> callback) {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            String normalizedUsername = username.trim().toLowerCase();
            int existingCount = userDao.countByNormalizedUsername(normalizedUsername);

            mainHandler.postDelayed(() -> {
                if (existingCount > 0) {
                    callback.onError("That username is already taken. Please choose another one.");
                    return;
                }

                UserEntity userEntity = new UserEntity(
                        normalizedUsername,
                        username.trim(),
                        email.trim(),
                        phoneNumber.trim(),
                        password,
                        ""
                );
                AppDatabase.getDatabaseExecutor().execute(() -> userDao.insertUser(userEntity));

                StudentProfile studentProfile = mapToStudentProfile(userEntity);
                sessionStore.setCurrentStudent(studentProfile);
                callback.onSuccess(studentProfile);
            }, 900L);
        });
    }

    public void updateStoredInterests(String username, List<String> selectedInterests) {
        AppDatabase.getDatabaseExecutor().execute(() -> {
            String normalizedUsername = username.trim().toLowerCase();
            UserEntity userEntity = userDao.getUserByNormalizedUsername(normalizedUsername);
            if (userEntity != null) {
                userEntity.setInterestsCsv(joinInterests(selectedInterests));
                userDao.updateUser(userEntity);
            }
        });
    }

    private StudentProfile mapToStudentProfile(UserEntity userEntity) {
        return new StudentProfile(
                userEntity.getUsername(),
                userEntity.getEmail(),
                userEntity.getPhoneNumber(),
                parseInterests(userEntity.getInterestsCsv())
        );
    }

    private List<String> parseInterests(String interestsCsv) {
        if (interestsCsv == null || interestsCsv.trim().isEmpty()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(Arrays.asList(interestsCsv.split("\\|")));
    }

    private String joinInterests(List<String> selectedInterests) {
        if (selectedInterests == null || selectedInterests.isEmpty()) {
            return "";
        }
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < selectedInterests.size(); i++) {
            builder.append(selectedInterests.get(i));
            if (i < selectedInterests.size() - 1) {
                builder.append("|");
            }
        }
        return builder.toString();
    }
}
