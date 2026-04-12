package com.example.task61d.data.local.room;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "users")
public class UserEntity {

    @PrimaryKey
    @NonNull
    private String normalizedUsername;
    private String username;
    private String email;
    private String phoneNumber;
    private String password;
    private String interestsCsv;

    public UserEntity(@NonNull String normalizedUsername, String username, String email,
                      String phoneNumber, String password, String interestsCsv) {
        this.normalizedUsername = normalizedUsername;
        this.username = username;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.password = password;
        this.interestsCsv = interestsCsv;
    }

    @NonNull
    public String getNormalizedUsername() {
        return normalizedUsername;
    }

    public void setNormalizedUsername(@NonNull String normalizedUsername) {
        this.normalizedUsername = normalizedUsername;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getInterestsCsv() {
        return interestsCsv;
    }

    public void setInterestsCsv(String interestsCsv) {
        this.interestsCsv = interestsCsv;
    }
}
