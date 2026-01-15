package com.tr.smartsolar;

import java.util.ArrayList;
import java.util.List;

public class OrderModel {
    public String id;
    private String userEmail;
    private double amount;
    private String status;
    private String trackingStatus;
    private String address;
    private String assignedTechEmail;
    private String paymentMethod;
    private boolean isCustomSystem;
    private List<String> itemNames;
    private long timestamp; // Vital for Renewal Reminders

    public OrderModel() {}

    // Getters and Setters
    public String getDocumentId() { return id; }
    public void setDocumentId(String id) { this.id = id; }

    public String getUserEmail() { return userEmail; }
    public double getAmount() { return amount; }
    public String getStatus() { return status; }
    public String getTrackingStatus() { return trackingStatus; }
    public String getAddress() { return address; }
    public long getTimestamp() { return timestamp; }

    public String getPaymentMethod() { return paymentMethod; }
    public boolean isCustomSystem() { return isCustomSystem; }

    // This fixes the AdminOrderActivity error
    public List<String> getItemNames() {
        return itemNames != null ? itemNames : new ArrayList<>();
    }
}