package com.example.tagaato;

import java.util.List;

public class ProfileModel {
    private String fullName;
    private String jobName;
    private String description;
    private String timePosted;
    private String jobType;
    private String availability;
    private String photo; // profile picture
    private List<String> imageUris; // multiple post images

    // ✅ Updated constructor to include fullName
    public ProfileModel(String fullName, String jobName, String description, String timePosted,
                        String jobType, String availability, String photo, List<String> imageUris) {
        this.fullName = fullName;
        this.jobName = jobName;
        this.description = description;
        this.timePosted = timePosted;
        this.jobType = jobType;
        this.availability = availability;
        this.photo = photo;
        this.imageUris = imageUris;
    }

    // ✅ Getters
    public String getFullName() {
        return fullName;
    }

    public String getJobName() {
        return jobName;
    }

    public String getDescription() {
        return description;
    }

    public String getTimePosted() {
        return timePosted;
    }

    public String getJobType() {
        return jobType;
    }

    public String getAvailability() {
        return availability;
    }

    public String getPhoto() {
        return photo;
    }

    public List<String> getImageUris() {
        return imageUris;
    }

    // ✅ Setter for fullName (if needed)
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}
