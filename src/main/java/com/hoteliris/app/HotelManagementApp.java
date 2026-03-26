package com.hoteliris.app;

import com.hoteliris.model.Customer;
import com.hoteliris.model.Room;
import com.hoteliris.model.RoomType;
import com.hoteliris.service.HotelService;
import javafx.application.Application;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class HotelManagementApp extends Application {
    private final HotelService hotelService = new HotelService();
    private TableView<Room> roomTable;
    private TableView<Customer> customerTable;
    private ComboBox<Integer> bookingRoomCombo;
    private ComboBox<Integer> checkoutRoomCombo;

    @Override
    public void start(Stage stage) {
        TabPane tabPane = new TabPane();
        tabPane.getTabs().add(createRoomManagementTab());
        tabPane.getTabs().add(createCustomerBookingTab());
        tabPane.getTabs().add(createCheckoutTab());
        refreshAllViews();

        Scene scene = new Scene(tabPane, 900, 600);
        stage.setTitle("Hotel Management System");
        stage.setScene(scene);
        stage.show();
    }

    private Tab createRoomManagementTab() {
        Tab tab = new Tab("Room Management");
        tab.setClosable(false);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        TextField roomNumberField = new TextField();
        roomNumberField.setPromptText("Enter room number");
        ComboBox<RoomType> roomTypeCombo = new ComboBox<>();
        roomTypeCombo.setItems(FXCollections.observableArrayList(RoomType.values()));
        roomTypeCombo.setPromptText("Select room type");
        TextField priceField = new TextField();
        priceField.setPromptText("Enter price per day");

        form.add(new Label("Room Number:"), 0, 0);
        form.add(roomNumberField, 1, 0);
        form.add(new Label("Room Type:"), 0, 1);
        form.add(roomTypeCombo, 1, 1);
        form.add(new Label("Price per Day:"), 0, 2);
        form.add(priceField, 1, 2);

        Label messageLabel = new Label();

        Button addRoomButton = new Button("Add Room");
        Button showAllButton = new Button("View All Rooms");
        Button showAvailableButton = new Button("Show Available Rooms");

        HBox buttonBar = new HBox(10, addRoomButton, showAllButton, showAvailableButton);

        roomTable = createRoomTable();
        refreshRoomTableAll();

        addRoomButton.setOnAction(event -> {
            try {
                int roomNumber = Integer.parseInt(roomNumberField.getText().trim());
                double price = Double.parseDouble(priceField.getText().trim());
                RoomType roomType = roomTypeCombo.getValue();

                boolean isAdded = hotelService.addRoom(roomNumber, roomType, price);
                if (isAdded) {
                    showInfo("Room added successfully.");
                    messageLabel.setText("Room added successfully.");
                    clearFields(roomNumberField, priceField);
                    roomTypeCombo.getSelectionModel().clearSelection();
                    refreshAllViews();
                } else {
                    showError("Invalid input or duplicate room number.");
                    messageLabel.setText("Failed: invalid input or room already exists.");
                }
            } catch (NumberFormatException ex) {
                showError("Room number and price must be numeric values.");
                messageLabel.setText("Failed: enter valid numeric values.");
            }
        });

        showAllButton.setOnAction(event -> {
            refreshRoomTableAll();
            messageLabel.setText("Showing all rooms.");
        });

        showAvailableButton.setOnAction(event -> {
            roomTable.setItems(hotelService.getAvailableRooms());
            messageLabel.setText("Showing available rooms only.");
        });

        VBox content = new VBox(12, form, buttonBar, messageLabel, roomTable);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    private Tab createCustomerBookingTab() {
        Tab tab = new Tab("Customer Booking");
        tab.setClosable(false);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        TextField customerNameField = new TextField();
        customerNameField.setPromptText("Enter customer name");
        TextField contactField = new TextField();
        contactField.setPromptText("Enter contact number");
        bookingRoomCombo = new ComboBox<>();
        bookingRoomCombo.setPromptText("Select room number");

        form.add(new Label("Customer Name:"), 0, 0);
        form.add(customerNameField, 1, 0);
        form.add(new Label("Contact Number:"), 0, 1);
        form.add(contactField, 1, 1);
        form.add(new Label("Room Number:"), 0, 2);
        form.add(bookingRoomCombo, 1, 2);

        Label messageLabel = new Label();

        Button bookButton = new Button("Book Room");
        bookButton.setOnAction(event -> {
            Integer roomNumber = bookingRoomCombo.getValue();
            if (roomNumber == null) {
                showError("Please select a room number.");
                messageLabel.setText("Failed: room number not selected.");
                return;
            }

            boolean booked = hotelService.bookRoom(
                    customerNameField.getText(),
                    contactField.getText(),
                    roomNumber
            );
            if (booked) {
                showInfo("Room booked successfully.");
                messageLabel.setText("Booking successful.");
                clearFields(customerNameField, contactField);
                bookingRoomCombo.getSelectionModel().clearSelection();
                refreshAllViews();
            } else {
                showError("Booking failed. Room may be occupied or details invalid.");
                messageLabel.setText("Booking failed.");
            }
        });

        customerTable = createCustomerTable();
        refreshCustomerTable();

        VBox content = new VBox(12, form, new HBox(10, bookButton), messageLabel, customerTable);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    private Tab createCheckoutTab() {
        Tab tab = new Tab("Checkout");
        tab.setClosable(false);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        checkoutRoomCombo = new ComboBox<>();
        checkoutRoomCombo.setPromptText("Select occupied room");
        form.add(new Label("Room Number:"), 0, 0);
        form.add(checkoutRoomCombo, 1, 0);

        Label messageLabel = new Label();
        Button checkoutButton = new Button("Checkout Room");
        checkoutButton.setOnAction(event -> {
            Integer roomNumber = checkoutRoomCombo.getValue();
            if (roomNumber == null) {
                showError("Please select an occupied room.");
                messageLabel.setText("Checkout failed: no room selected.");
                return;
            }

            boolean checkedOut = hotelService.checkoutRoom(roomNumber);
            if (checkedOut) {
                showInfo("Checkout completed and room is now available.");
                messageLabel.setText("Checkout successful.");
                checkoutRoomCombo.getSelectionModel().clearSelection();
                refreshAllViews();
            } else {
                showError("Checkout failed. Selected room may already be available.");
                messageLabel.setText("Checkout failed.");
            }
        });

        VBox content = new VBox(12, form, new HBox(10, checkoutButton), messageLabel);
        content.setPadding(new Insets(10));
        tab.setContent(content);
        return tab;
    }

    private TableView<Room> createRoomTable() {
        TableView<Room> table = new TableView<>();

        TableColumn<Room, Number> numberCol = new TableColumn<>("Room Number");
        numberCol.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getRoomNumber()));

        TableColumn<Room, String> typeCol = new TableColumn<>("Room Type");
        typeCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getRoomType().name()));

        TableColumn<Room, Number> priceCol = new TableColumn<>("Price per Day");
        priceCol.setCellValueFactory(cell -> new SimpleDoubleProperty(cell.getValue().getPricePerDay()));

        TableColumn<Room, Boolean> availableCol = new TableColumn<>("Available");
        availableCol.setCellValueFactory(cell -> new SimpleBooleanProperty(cell.getValue().isAvailable()));

        TableColumn<Room, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getAvailabilityStatus()));

        table.getColumns().add(numberCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(priceCol);
        table.getColumns().add(availableCol);
        table.getColumns().add(statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        return table;
    }

    private TableView<Customer> createCustomerTable() {
        TableView<Customer> table = new TableView<>();

        TableColumn<Customer, String> nameCol = new TableColumn<>("Customer Name");
        nameCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getName()));

        TableColumn<Customer, String> contactCol = new TableColumn<>("Contact Number");
        contactCol.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getContactNumber()));

        TableColumn<Customer, Number> roomCol = new TableColumn<>("Room Number");
        roomCol.setCellValueFactory(cell -> new SimpleIntegerProperty(cell.getValue().getRoomNumber()));

        table.getColumns().add(nameCol);
        table.getColumns().add(contactCol);
        table.getColumns().add(roomCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        return table;
    }

    private void refreshAllViews() {
        refreshRoomTableAll();
        refreshCustomerTable();
        refreshRoomSelectors();
    }

    private void refreshRoomTableAll() {
        roomTable.setItems(hotelService.getRooms());
    }

    private void refreshCustomerTable() {
        customerTable.setItems(hotelService.getCustomers());
    }

    private void refreshRoomSelectors() {
        bookingRoomCombo.getItems().clear();
        checkoutRoomCombo.getItems().clear();

        for (Room room : hotelService.getRooms()) {
            if (room.isAvailable()) {
                bookingRoomCombo.getItems().add(room.getRoomNumber());
            } else {
                checkoutRoomCombo.getItems().add(room.getRoomNumber());
            }
        }
    }

    private void clearFields(TextField... fields) {
        for (TextField field : fields) {
            field.clear();
        }
    }

    private void showInfo(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
