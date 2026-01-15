package com.tr.smartsolar;

public class CartItem {
    private String id; // Firestore Document ID
    private String productName;
    private String description;
    private double price;
    private String category; // "Product", "Service", or "CustomSystem"
    private String imageUrl;

    public CartItem() {} // Required for Firestore

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getProductName() { return productName; }
    public String getDescription() { return description; }
    public double getPrice() { return price; }
    public String getCategory() { return category; }
    public String getImageUrl() { return imageUrl; }
}