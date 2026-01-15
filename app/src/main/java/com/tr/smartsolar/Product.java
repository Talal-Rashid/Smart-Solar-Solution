package com.tr.smartsolar;

public class Product {
    private String name;
    private String description;
    private Object price;
    private String imageUrl;
    private long stockCount;
    private String category;

    // 1. REQUIRED for Firebase (No-argument constructor)
    public Product() {}

    // 2. REQUIRED for SystemBuilder and VendorInventory (Multi-argument constructor)
    public Product(String name, String description, double price, String imageUrl) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getImageUrl() { return imageUrl; }
    public long getStockCount() { return stockCount; }
    public String getCategory() { return category; }

    // Robust Price handling for Firestore data type mismatch
    public double getPrice() {
        if (price instanceof Number) {
            return ((Number) price).doubleValue();
        } else if (price instanceof String) {
            try {
                return Double.parseDouble((String) price);
            } catch (Exception e) {
                return 0.0;
            }
        }
        return 0.0;
    }
}