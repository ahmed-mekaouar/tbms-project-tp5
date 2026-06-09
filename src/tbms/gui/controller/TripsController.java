package tbms.gui.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import tbms.gui.model.TripRow;

import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class TripsController implements Initializable {

    private static final DateTimeFormatter DISPLAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Connection connection;

    @FXML private TableView<TripRow> tableTrips;
    @FXML private TableColumn<TripRow, Integer> colTripId;
    @FXML private TableColumn<TripRow, String>  colTripName;
    @FXML private TableColumn<TripRow, String>  colDepartureDt;
    @FXML private TableColumn<TripRow, String>  colReturnDt;
    @FXML private TableColumn<TripRow, String>  colDestination;
    @FXML private TableColumn<TripRow, String>  colStatus;
    @FXML private TableColumn<TripRow, Double>  colPricePerSeat;

    @FXML private TextField fieldTripName;
    @FXML private DatePicker fieldDepartureDate;
    @FXML private ComboBox<String> fieldDepartureTime;
    @FXML private DatePicker fieldReturnDate;
    @FXML private ComboBox<String> fieldReturnTime;
    @FXML private TextField fieldDestination;
    @FXML private ComboBox<String> comboStatus;
    @FXML private TextField fieldPricePerSeat;
    @FXML private Label labelStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colTripId.setCellValueFactory(new PropertyValueFactory<>("tripId"));
        colTripName.setCellValueFactory(new PropertyValueFactory<>("tripName"));
        colDepartureDt.setCellValueFactory(new PropertyValueFactory<>("departureDt"));
        colReturnDt.setCellValueFactory(new PropertyValueFactory<>("returnDt"));
        colDestination.setCellValueFactory(new PropertyValueFactory<>("destination"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colPricePerSeat.setCellValueFactory(new PropertyValueFactory<>("pricePerSeat"));

        fieldDepartureTime.setItems(createTimeOptions());
        fieldReturnTime.setItems(createTimeOptions());

        comboStatus.setItems(FXCollections.observableArrayList(
            "active", "cancelled", "completed", "pending"
        ));

        tableTrips.getSelectionModel().selectedItemProperty().addListener((obs, oldTrip, selectedTrip) -> fillForm(selectedTrip));
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
        handleLoadTrips();
    }

    @FXML
    private void handleLoadTrips() {
        if (connection == null) {
            showError("No database connection.");
            return;
        }
        ObservableList<TripRow> rows = FXCollections.observableArrayList();
        String sql = "SELECT trip_id, trip_name, departure_dt, return_dt, destination, status, price_per_seat " +
                     "FROM trips ORDER BY trip_id";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp departure = rs.getTimestamp("departure_dt");
                Timestamp returnDt = rs.getTimestamp("return_dt");
                rows.add(new TripRow(
                    rs.getInt("trip_id"),
                    rs.getString("trip_name"),
                    formatTimestamp(departure),
                    formatTimestamp(returnDt),
                    rs.getString("destination"),
                    rs.getString("status"),
                    rs.getDouble("price_per_seat")
                ));
            }
            tableTrips.setItems(rows);
            setStatus(rows.size() + " trips loaded.", false);
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleInsertTrip() {
        if (connection == null) {
            showError("No database connection.");
            return;
        }
        String sql = "INSERT INTO trips (trip_name, departure_dt, return_dt, destination, status, price_per_seat) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            Timestamp departure = toTimestamp(fieldDepartureDate, fieldDepartureTime, "departure");
            Timestamp returnDt = toTimestamp(fieldReturnDate, fieldReturnTime, "return");
            ps.setString(1, fieldTripName.getText().trim());
            ps.setTimestamp(2, departure);
            ps.setTimestamp(3, returnDt);
            ps.setString(4, fieldDestination.getText().trim());
            ps.setString(5, comboStatus.getValue() != null ? comboStatus.getValue() : "active");
            ps.setDouble(6, Double.parseDouble(fieldPricePerSeat.getText().trim()));
            ps.executeUpdate();
            setStatus("Trip inserted.", false);
            handleLoadTrips();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdateTrip() {
        TripRow selected = tableTrips.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a trip first.");
            return;
        }
        String sql = "UPDATE trips SET trip_name=?, departure_dt=?, return_dt=?, destination=?, status=?, price_per_seat=? " +
                     "WHERE trip_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            Timestamp departure = toTimestamp(fieldDepartureDate, fieldDepartureTime, "departure");
            Timestamp returnDt = toTimestamp(fieldReturnDate, fieldReturnTime, "return");
            ps.setString(1, fieldTripName.getText().trim());
            ps.setTimestamp(2, departure);
            ps.setTimestamp(3, returnDt);
            ps.setString(4, fieldDestination.getText().trim());
            ps.setString(5, comboStatus.getValue() != null ? comboStatus.getValue() : selected.getStatus());
            ps.setDouble(6, Double.parseDouble(fieldPricePerSeat.getText().trim()));
            ps.setInt(7, selected.getTripId());
            ps.executeUpdate();
            setStatus("Trip updated.", false);
            handleLoadTrips();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleDeleteTrip() {
        TripRow selected = tableTrips.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a trip first.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete trip #" + selected.getTripId() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "DELETE FROM trips WHERE trip_id=?")) {
                    ps.setInt(1, selected.getTripId());
                    ps.executeUpdate();
                    setStatus("Trip deleted.", false);
                    handleLoadTrips();
                } catch (SQLException e) {
                    showError(e.getMessage());
                }
            }
        });
    }

    private void setStatus(String msg, boolean isError) {
        if (labelStatus != null) {
            labelStatus.setText(msg);
            labelStatus.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
        }
    }

    private void showError(String msg) {
        setStatus("Error: " + msg, true);
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.showAndWait();
    }

    private ObservableList<String> createTimeOptions() {
        ObservableList<String> times = FXCollections.observableArrayList();
        for (int hour = 0; hour < 24; hour++) {
            times.add(String.format("%02d:00", hour));
            times.add(String.format("%02d:30", hour));
        }
        return times;
    }

    private Timestamp toTimestamp(DatePicker datePicker, ComboBox<String> timeCombo, String label) {
        LocalDate date = datePicker.getValue();
        String timeValue = timeCombo.getValue();
        if (date == null || timeValue == null || timeValue.isBlank()) {
            throw new IllegalArgumentException("Please choose a " + label + " date and time.");
        }

        LocalTime time = LocalTime.parse(timeValue);
        return Timestamp.valueOf(LocalDateTime.of(date, time));
    }

    private String formatTimestamp(Timestamp timestamp) {
        return timestamp == null ? "" : timestamp.toLocalDateTime().format(DISPLAY_FORMAT);
    }

    private void fillForm(TripRow trip) {
        if (trip == null) {
            return;
        }

        fieldTripName.setText(trip.getTripName());
        fieldDestination.setText(trip.getDestination());
        comboStatus.setValue(trip.getStatus());
        fieldPricePerSeat.setText(String.valueOf(trip.getPricePerSeat()));

        applyDateTime(fieldDepartureDate, fieldDepartureTime, trip.getDepartureDt());
        applyDateTime(fieldReturnDate, fieldReturnTime, trip.getReturnDt());
    }

    private void applyDateTime(DatePicker datePicker, ComboBox<String> timeCombo, String value) {
        if (value == null || value.isBlank()) {
            datePicker.setValue(null);
            timeCombo.setValue(null);
            return;
        }

        LocalDateTime dateTime = LocalDateTime.parse(value, DISPLAY_FORMAT);
        datePicker.setValue(dateTime.toLocalDate());
        timeCombo.setValue(String.format("%02d:%02d", dateTime.getHour(), dateTime.getMinute()));
    }
}