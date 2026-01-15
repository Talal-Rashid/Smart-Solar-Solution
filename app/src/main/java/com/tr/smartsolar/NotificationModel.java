package com.tr.smartsolar;

public class NotificationModel {
    private String title, message;
    public NotificationModel() {} // Required for Firestore
    public NotificationModel(String title, String message) {
        this.title = title;
        this.message = message;
    }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
}