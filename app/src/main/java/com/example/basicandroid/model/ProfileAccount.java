package com.example.basicandroid.model;

public class ProfileAccount {
    private int profileId;
    private int userId;
    private String fullName;
    private String gender;
    private int age;

    public ProfileAccount(int profileId, int userId, String fullName, String gender, int age) {
        this.profileId = profileId;
        this.userId = userId;
        this.fullName = fullName;
        this.gender = gender;
        this.age = age;
    }

    // Getters và Setters
    public int getProfileId() { return profileId; }
    public void setProfileId(int profileId) { this.profileId = profileId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
}
