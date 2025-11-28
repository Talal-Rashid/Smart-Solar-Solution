package com.example.myapplication;

public class User {
    private String firstName, lastName, phone, email, pinCode, address, city, type;

    // Empty constructor for Firestore
    public User() {}

    public User(String firstName, String lastName, String phone, String email,
                String pinCode, String address, String city, String type) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phone = phone;
        this.email = email;
        this.pinCode = pinCode;
        this.address = address;
        this.city = city;
        this.type = type;
    }

    // Getters for Firestore data access
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getPinCode() { return pinCode; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public String getType() { return type; }
}