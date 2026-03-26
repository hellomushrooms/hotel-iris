package com.hoteliris.service;

import com.hoteliris.model.Customer;
import com.hoteliris.model.Room;
import com.hoteliris.model.RoomType;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class HotelService {
    private final ObservableList<Room> rooms = FXCollections.observableArrayList();
    private final ObservableList<Customer> customers = FXCollections.observableArrayList();

    public HotelService() {
        seedSampleRooms();
    }

    private void seedSampleRooms() {
        addRoom(101, RoomType.SINGLE, 1200.0);
        addRoom(102, RoomType.DOUBLE, 1800.0);
        addRoom(201, RoomType.DELUXE, 2800.0);
    }

    public ObservableList<Room> getRooms() {
        return rooms;
    }

    public ObservableList<Customer> getCustomers() {
        return customers;
    }

    public boolean addRoom(int roomNumber, RoomType roomType, double pricePerDay) {
        if (roomNumber <= 0 || pricePerDay <= 0 || roomType == null || findRoomByNumber(roomNumber) != null) {
            return false;
        }
        rooms.add(new Room(roomNumber, roomType, pricePerDay));
        return true;
    }

    public ObservableList<Room> getAvailableRooms() {
        ObservableList<Room> availableRooms = FXCollections.observableArrayList();
        for (Room room : rooms) {
            if (room.isAvailable()) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    public boolean bookRoom(String customerName, String contactNumber, int roomNumber) {
        if (customerName == null || customerName.isBlank() || contactNumber == null || contactNumber.isBlank()) {
            return false;
        }
        Room room = findRoomByNumber(roomNumber);
        if (room == null || !room.isAvailable()) {
            return false;
        }
        room.setAvailable(false);
        customers.add(new Customer(customerName.trim(), contactNumber.trim(), roomNumber));
        return true;
    }

    public boolean checkoutRoom(int roomNumber) {
        Room room = findRoomByNumber(roomNumber);
        if (room == null || room.isAvailable()) {
            return false;
        }

        Customer bookedCustomer = null;
        for (Customer customer : customers) {
            if (customer.getRoomNumber() == roomNumber) {
                bookedCustomer = customer;
                break;
            }
        }

        if (bookedCustomer != null) {
            customers.remove(bookedCustomer);
        }
        room.setAvailable(true);
        return true;
    }

    public Room findRoomByNumber(int roomNumber) {
        for (Room room : rooms) {
            if (room.getRoomNumber() == roomNumber) {
                return room;
            }
        }
        return null;
    }
}
