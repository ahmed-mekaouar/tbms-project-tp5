package tbms.gui.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.util.ResourceBundle;

public class MainController implements Initializable {

    @FXML private TabPane tabPane;
    @FXML private Tab tabReservations;
    @FXML private Tab tabPassengers;
    @FXML private Tab tabTrips;
    @FXML private Tab tabBookingGroups;

    private Connection connection;
    private String dsnPath;
    private ReservationsController reservationsController;
    private PassengersController passengersController;
    private TripsController tripsController;
    private BookingGroupsController bookingGroupsController;

    public void setConnection(Connection con) {
        this.connection = con;
        applyConnectionToTabs();
    }
    public void setDsnPath(String path)       { this.dsnPath = path; }

    @FXML
    private void handleReconnect() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/tbms/gui/view/login.fxml"));
            Scene scene = new Scene(loader.load(), 520, 400);
            Stage stage = (Stage) tabPane.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("TBMS - Login");
            if (connection != null && !connection.isClosed()) connection.close();
        } catch (Exception e) {
            showError("Could not return to login: " + e.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadTabContent(tabReservations, "/tbms/gui/view/reservations.fxml");
        loadTabContent(tabPassengers, "/tbms/gui/view/passengers.fxml");
        loadTabContent(tabTrips, "/tbms/gui/view/trips.fxml");
        loadTabContent(tabBookingGroups, "/tbms/gui/view/booking_groups.fxml");
        applyConnectionToTabs();
    }

    private void loadTabContent(Tab tab, String fxmlPath) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        try {
            tab.setContent(loader.load());
            Object controller = loader.getController();
            if (controller instanceof ReservationsController) {
                reservationsController = (ReservationsController) controller;
            } else if (controller instanceof PassengersController) {
                passengersController = (PassengersController) controller;
            } else if (controller instanceof TripsController) {
                tripsController = (TripsController) controller;
            } else if (controller instanceof BookingGroupsController) {
                bookingGroupsController = (BookingGroupsController) controller;
            }
        } catch (IOException e) {
            showError("Failed to load " + fxmlPath + ": " + e.getMessage());
        }
    }

    public void setConnection(Connection con, String path) {
        this.connection = con;
        this.dsnPath = path;
        applyConnectionToTabs();
    }

    private void applyConnectionToTabs() {
        if (connection == null) {
            return;
        }
        if (reservationsController != null) {
            reservationsController.setConnection(connection);
        }
        if (passengersController != null) {
            passengersController.setConnection(connection);
        }
        if (tripsController != null) {
            tripsController.setConnection(connection);
        }
        if (bookingGroupsController != null) {
            bookingGroupsController.setConnection(connection);
        }
    }

    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}