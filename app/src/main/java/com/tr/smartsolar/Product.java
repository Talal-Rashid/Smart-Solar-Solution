package com.tr.smartsolar;

public class Product {
    private String name;
    private String description;
    private double price; // Changed from String to double
    private String imageUrl;

    public Product(String name, String description, double price, String imageUrl) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.imageUrl = imageUrl;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public double getPrice() { return price; } // Returns a number for math
    public String getImageUrl() { return imageUrl; }
}