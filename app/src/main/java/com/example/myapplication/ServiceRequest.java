package com.example.myapplication;

public class ServiceRequest {
    public String serviceType;
    public String date;
    public String status;  // <--- Fixed!
    public String address;
    public String email;
    public String getEmail() { return email; }
// (And add "email" to your constructor if you want, but Firestore handles it automatically via setters/getters)

    // Empty constructor needed for Firestore
    public ServiceRequest() {}

    public ServiceRequest(String serviceType, String date, String status, String address) {
        this.serviceType = serviceType;
        this.date = date;
        this.status = status;
        this.address = address;
    }

    public String getServiceType() { return serviceType; }
    public String getDate() { return date; }
    public String getStatus() { return status; }
    public String getAddress() { return address; }
}