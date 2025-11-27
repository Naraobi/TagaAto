package com.example.tagaato;

public class ReportModel {
    private String laborerId, laborerName, laborerPhoto, jobName, jobDate;

    public ReportModel(String laborerId, String laborerName, String laborerPhoto, String jobName, String jobDate) {
        this.laborerId = laborerId;
        this.laborerName = laborerName;
        this.laborerPhoto = laborerPhoto;
        this.jobName = jobName;
        this.jobDate = jobDate;
    }

    public String getLaborerId() { return laborerId; }
    public String getLaborerName() { return laborerName; }
    public String getLaborerPhoto() { return laborerPhoto; }
    public String getJobName() { return jobName; }
    public String getJobDate() { return jobDate; }
}
