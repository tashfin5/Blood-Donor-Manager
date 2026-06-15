package com.example.blooddonormanager;

public class Donor {
    public String id, name, bloodGroup, phone, location, type;
    public String addedBy;

    public Donor() {} // For Firebase

    // Updated constructor to support 6 arguments
    public Donor(String id, String name, String bloodGroup, String phone, String location, String type) {
        this.id = id;
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.phone = phone;
        this.location = location;
        this.type = type;
    }
}