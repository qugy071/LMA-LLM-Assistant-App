package com.example.task61d.data.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class StudentProfile implements Serializable {

    private final String username;
    private final String email;
    private final String phoneNumber;
    private List<String> selectedInterests;

    public StudentProfile(String username, String email, String phoneNumber, List<String> selectedInterests) {
        this.username = username;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.selectedInterests = new ArrayList<>(selectedInterests);
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public List<String> getSelectedInterests() {
        return new ArrayList<>(selectedInterests);
    }

    public void setSelectedInterests(List<String> selectedInterests) {
        this.selectedInterests = new ArrayList<>(selectedInterests);
    }
}
