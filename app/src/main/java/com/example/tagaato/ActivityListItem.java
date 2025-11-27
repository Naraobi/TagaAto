package com.example.tagaato;

public class ActivityListItem {
    private boolean isHeader;
    private String header;
    private BookingModel booking;

    // Constructor for header
    public ActivityListItem(boolean isHeader, String header) {
        this.isHeader = isHeader;
        this.header = header;
    }

    // Constructor for booking item
    public ActivityListItem(boolean isHeader, BookingModel booking) {
        this.isHeader = isHeader;
        this.booking = booking;
    }

    public boolean isHeader() {
        return isHeader;
    }

    public String getHeader() {
        return header;
    }

    public BookingModel getBooking() {
        return booking;
    }
}
