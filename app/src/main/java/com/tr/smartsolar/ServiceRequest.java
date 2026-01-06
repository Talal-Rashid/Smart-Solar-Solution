package com.tr.smartsolar;

public class ServiceRequest {
    // Fields must be public or have public getters/setters
    private String serviceType;
    private String date;
    private String status;
    private String address;
    private String email;
    private String notes; // Added to match your ServicesActivity save logic

    // MANDATORY: Empty constructor for Firestore
    public ServiceRequest() {}

    // Full Constructor
    public ServiceRequest(String serviceType, String date, String status, String address, String email, String notes) {
        this.serviceType = serviceType;
        this.date = date;
        this.status = status;
        this.address = address;
        this.email = email;
        this.notes = notes;
    }

    // GETTERS AND SETTERS (Firestore uses these to map the data)
    public String getServiceType() { return serviceType; }
    public void setServiceType(String serviceType) { this.serviceType = serviceType; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}