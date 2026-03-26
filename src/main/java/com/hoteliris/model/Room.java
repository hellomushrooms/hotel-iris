package com.hoteliris.model;

public class Room {
    private final int roomNumber;
    private final RoomType roomType;
    private final double pricePerDay;
    private boolean available;

    public Room(int roomNumber, RoomType roomType, double pricePerDay) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.pricePerDay = pricePerDay;
        this.available = true;
    }

    public int getRoomNumber() {
        return roomNumber;
    }

    public RoomType getRoomType() {
        return roomType;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getAvailabilityStatus() {
        return available ? "Available" : "Occupied";
    }
}
