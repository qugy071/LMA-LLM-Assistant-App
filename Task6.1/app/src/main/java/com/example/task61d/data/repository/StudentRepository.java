package com.example.task61d.data.repository;

import com.example.task61d.data.local.InMemorySessionStore;
import com.example.task61d.data.model.StudentProfile;

import java.util.List;

public class StudentRepository {

    private static StudentRepository instance;
    private final InMemorySessionStore sessionStore;
    private final AuthRepository authRepository;

    private StudentRepository() {
        sessionStore = InMemorySessionStore.getInstance();
        authRepository = AuthRepository.getInstance();
    }

    public static synchronized StudentRepository getInstance() {
        if (instance == null) {
            instance = new StudentRepository();
        }
        return instance;
    }

    public StudentProfile getCurrentStudent() {
        return sessionStore.getCurrentStudent();
    }

    public void saveInterests(List<String> selectedInterests) {
        StudentProfile student = sessionStore.getCurrentStudent();
        if (student != null) {
            student.setSelectedInterests(selectedInterests);
            sessionStore.setCurrentStudent(student);
            authRepository.updateStoredInterests(student.getUsername(), selectedInterests);
        }
    }
}
