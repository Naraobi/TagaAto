package com.example.tagaato;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class postmodel implements Serializable {
    private static final String BASE_URL = "https://tagaato.swuitapp.com/TagaAto/uploads/posts/";

    private String jobName;
    private String jobDescription;
    private String jobType;
    private long postId;
    private String availableDays;
    private String username;
    private String laborerId;
    private String photo;
    private String salary;
    private List<String> imageUris = new ArrayList<>();
    private long postTime; // in milliseconds
    private String postDate;
    private String location;

    public postmodel() {}

    public postmodel(long postId, String jobName, String jobDescription, String jobType, String availableDays,
                     String username, String photo, List<String> imageUris, long postTime,
                     String salary, String laborerId, String postDate, String location) {
        this.postId = postId;
        this.jobName = jobName;
        this.jobDescription = jobDescription;
        this.jobType = jobType;
        this.availableDays = availableDays;
        this.username = username;
        this.setPhoto(photo);
        this.setImageUris(imageUris);
        this.postTime = postTime; // store milliseconds directly
        this.salary = salary;
        this.postDate = postDate;
        this.laborerId = laborerId;
        this.location = location;
    }

    // Getters
    public long getPostId() { return postId; }
    public String getJobName() { return jobName; }
    public String getJobDescription() { return jobDescription; }
    public String getJobType() { return jobType; }
    public String getAvailableDays() { return availableDays; }
    public String getUsername() { return username; }
    public String getLaborerId() { return laborerId; }
    public String getPhoto() { return photo; }
    public String getSalary() { return salary; }
    public List<String> getImageUris() { return imageUris; }
    public long getPostTime() { return postTime; }
    public String getPostDate() { return postDate; }

    public String getLocation(){
        return location;
    }

    // Setters
    public void setPostId(long postId) { this.postId = postId; }
    public void setJobName(String jobName) { this.jobName = jobName; }
    public void setJobDescription(String jobDescription) { this.jobDescription = jobDescription; }
    public void setJobType(String jobType) { this.jobType = jobType; }
    public void setAvailableDays(String availableDays) { this.availableDays = availableDays; }
    public void setUsername(String username) { this.username = username; }
    public void setLaborerId(String laborerId) { this.laborerId = laborerId; }
    public void setPostDate(String postDate) { this.postDate = postDate; }
    public void setSalary(String salary) { this.salary = salary; }

    public void setPhoto(String photo) {
        if (photo != null && !photo.isEmpty()) {
            this.photo = photo.startsWith("http") ? photo : BASE_URL + photo;
        } else {
            this.photo = "";
        }
    }

    public void setImageUris(List<String> imageUris) {
        this.imageUris.clear();
        if (imageUris != null) {
            for (String uri : imageUris) {
                if (uri != null && !uri.isEmpty()) {
                    this.imageUris.add(uri.startsWith("http") ? uri : BASE_URL + uri);
                }
            }
        }
    }

    public void setPostTime(long postTime) {
        this.postTime = postTime; // milliseconds
    }
}
