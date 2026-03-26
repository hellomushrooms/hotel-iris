package com.hoteliris.model;

public class Customer {
    private final String name;
    private final String contactNumber;
    private final int roomNumber;

    public Customer(String name, String contactNumber, int roomNumber) {
        this.name = name;
        this.contactNumber = contactNumber;
        this.roomNumber = roomNumber;
    }

    public String getName() {
        return name;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public int getRoomNumber() {
        return roomNumber;
    }
}
