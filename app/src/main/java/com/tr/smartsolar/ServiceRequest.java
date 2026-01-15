package com.tr.smartsolar;

public class ServiceRequest {
    private String serviceType;
    private String packageSize; // e.g., Small Residential, Commercial
    private String location;    // e.g., Karachi, Lahore
    private double price;       // Dynamic price
    private String date;
    private String status;
    private String address;
    private String email;
    private String notes;
    private String paymentMethod;

    public ServiceRequest() {}

    // Updated Constructor
    public ServiceRequest(String serviceType, String packageSize, String location, double price, String date, String status, String address, String email, String notes, String paymentMethod) {
        this.serviceType = serviceType;
        this.packageSize = packageSize;
        this.location = location;
        this.price = price;
        this.date = date;
        this.status = status;
        this.address = address;
        this.email = email;
        this.notes = notes;
        this.paymentMethod = paymentMethod;
    }

    // Include Getters/Setters for new fields
    public String getPackageSize() { return packageSize; }
    public double getPrice() { return price; }
    public String getLocation() { return location; }
}