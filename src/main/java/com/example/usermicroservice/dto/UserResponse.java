package com.example.usermicroservice.dto;

public class UserResponse {

    private String username;
    private String email;
    private String profileImage;
    private String bio;
    private boolean aiEnabled;

    public UserResponse(String username, String email, String profileImage, String bio, boolean aiEnabled) {
        this.username = username;
        this.email = email;
        this.profileImage = profileImage;
        this.bio = bio;
        this.aiEnabled = aiEnabled;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getProfileImage() {
        return profileImage;
    }

    public String getBio() {
        return bio;
    }

    public boolean isAiEnabled() {
        return aiEnabled;
    }
    
    public void setAiEnabled(boolean aiEnabled) {
        this.aiEnabled = aiEnabled;
    }
}