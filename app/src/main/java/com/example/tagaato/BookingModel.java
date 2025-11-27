package com.example.tagaato;

public class BookingModel {
    private String id;
    private String jobName;
    private String jobDate;

    private String jobType;
    private String status;
    private String salary;
    private String laborerName;
    private String laborerPhoto;
    private String laborerId;
    private String clientId;
    private String timeslot;

    private String clientName;
    private String clientPhoto;

    private String availableDays;

    public BookingModel(String id, String jobName, String jobDate, String status,
                        String salary, String laborerName, String laborerId,
                        String jobType, String timeslot, String clientId, String laborerPhoto) {
        this.id = id;
        this.jobName = jobName;
        this.jobDate = jobDate;
        this.status = status;
        this.salary = salary;
        this.jobType= jobType;
        this.laborerName = laborerName;
        this.laborerId = laborerId;
        this.timeslot = timeslot;
        this.clientId = clientId;
        this.laborerPhoto = laborerPhoto;
    }

    public String getId() {
        return id;
    } // ✅ Added getter

    public String getLaborerId() {
        return laborerId;
    }

    public String getClientId() {
        return clientId;
    }

    public String getJobName() {
        return jobName;
    }

    public String getJobDate() {
        return jobDate;
    }

    public String getStatus() {
        return status;
    }

    public String getSalary() {
        return salary;
    }

    public String getLaborerName() {
        return laborerName;
    }

    public String getTimeslot() {
        return timeslot;
    }

    public String getLaborerPhoto() {
        return laborerPhoto;
    }

    public String getClientName() {
        return clientName;
    }

    public String getClientPhoto() {
        return clientPhoto;
    }

    public String getAvailableDays() {
        return availableDays;
    }

    public String getJobType() {
        return jobType;
    }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public void setClientPhoto(String clientPhoto) { this.clientPhoto = clientPhoto; }
    public void setStatus(String status) { this.status = status; } // ✅ New
    public void setLaborerPhoto(String laborerPhoto) { this.laborerPhoto = laborerPhoto; }

    public void setAvailableDays(String availableDays) {
        this.availableDays = availableDays;
    }
}
