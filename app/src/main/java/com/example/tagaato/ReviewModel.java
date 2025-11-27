package com.example.tagaato;

public class ReviewModel {
    private String jobName;
    private String rating;
    private String review;
    private String Date;
    private String clientName;
    private String laborerName;

    public ReviewModel(String laborerName, String jobName, String rating, String review, String Date, String clientName) {
        this.laborerName = laborerName;
        this.jobName = jobName;
        this.rating = rating;
        this.review = review;
        this.Date = Date;
        this.clientName = clientName;
    }

    public String getLaborerName() {
        return laborerName;
    }
    public String getJobName() { return jobName; }
    public String getRating() { return rating; }
    public String getReview() { return review; }
    public String getReviewDate() { return Date; }
    public String getClientName() { return clientName; } // ✅ Added getter
}
