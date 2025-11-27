package com.example.tagaato;

public class laborermodel {
    private String postId;      // <-- Added
    private String username;
    private String laborerId;
    private String jobName;
    private String jobType;
    private String photoUrl;
    private String location;

    // New fields for filtering
    private double estimatedPrice;
    private String gender;
    private int rating;

    public laborermodel(String postId, String username, String laborerId, String jobName, String jobType,
                        String photoUrl, String location, double estimatedPrice,
                        String gender, int rating) {

        this.postId = postId;           // <-- Added
        this.username = username;
        this.laborerId = laborerId;
        this.jobName = jobName;
        this.jobType = jobType;
        this.photoUrl = photoUrl;
        this.location = location;
        this.estimatedPrice = estimatedPrice;
        this.gender = gender;
        this.rating = rating;
    }

    public String getPostId() { return postId; }  // <-- Added getter
    public String getUsername() { return username; }
    public String getLaborerId() { return laborerId; }
    public String getJobName() { return jobName; }
    public String getJobType() { return jobType; }
    public String getPhotoUrl() { return photoUrl; }
    public String getLocation() { return location; }
    public double getEstimatedPrice() { return estimatedPrice; }
    public String getGender() { return gender; }
    public int getRating() { return rating; }
}
