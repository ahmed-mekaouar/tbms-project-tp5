package tbms.gui.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import tbms.gui.model.PassengerRow;

import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class PassengersController implements Initializable {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private Connection connection;

    @FXML private TableView<PassengerRow> tablePassengers;
    @FXML private TableColumn<PassengerRow, Integer> colPassId;
    @FXML private TableColumn<PassengerRow, String>  colFirstName;
    @FXML private TableColumn<PassengerRow, String>  colLastName;
    @FXML private TableColumn<PassengerRow, String>  colDateOfBirth;
    @FXML private TableColumn<PassengerRow, String>  colNationalId;
    @FXML private TableColumn<PassengerRow, String>  colPhoneNumber;
    @FXML private TableColumn<PassengerRow, String>  colGuardianName;
    @FXML private TableColumn<PassengerRow, String>  colGuardianPhone;
    @FXML private TableColumn<PassengerRow, Boolean> colHandicapped;
    @FXML private TableColumn<PassengerRow, String>  colProfession;

    @FXML private TextField fieldFirstName;
    @FXML private TextField fieldLastName;
    @FXML private DatePicker fieldDateOfBirth;
    @FXML private TextField fieldNationalId;
    @FXML private TextField fieldPhoneNumber;
    @FXML private TextField fieldGuardianName;
    @FXML private TextField fieldGuardianPhone;
    @FXML private CheckBox  checkHandicapped;
    @FXML private TextField fieldProfession;
    @FXML private Label     labelStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colPassId.setCellValueFactory(new PropertyValueFactory<>("passengerId"));
        colFirstName.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        colLastName.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        colDateOfBirth.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));
        colNationalId.setCellValueFactory(new PropertyValueFactory<>("nationalId"));
        colPhoneNumber.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        colGuardianName.setCellValueFactory(new PropertyValueFactory<>("guardianName"));
        colGuardianPhone.setCellValueFactory(new PropertyValueFactory<>("guardianPhone"));
        colHandicapped.setCellValueFactory(new PropertyValueFactory<>("isHandicapped"));
        colProfession.setCellValueFactory(new PropertyValueFactory<>("profession"));

        tablePassengers.getSelectionModel().selectedItemProperty().addListener((obs, oldPass, selectedPass) -> fillForm(selectedPass));
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
        handleLoadPassengers();
    }

    @FXML
    private void handleLoadPassengers() {
        ObservableList<PassengerRow> rows = FXCollections.observableArrayList();
        String sql =
            "SELECT passenger_id, first_name, last_name, date_of_birth, " +
            "       national_id, phone_number, guardian_name, guardian_phone, " +
            "       is_handicapped, profession " +
            "FROM passengers " +
            "ORDER BY passenger_id";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new PassengerRow(
                    rs.getInt("passenger_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    formatDate(rs.getDate("date_of_birth")),
                    rs.getString("national_id"),
                    rs.getString("phone_number"),
                    rs.getString("guardian_name"),
                    rs.getString("guardian_phone"),
                    rs.getBoolean("is_handicapped"),
                    rs.getString("profession")
                ));
            }
            tablePassengers.setItems(rows);
            setStatus(rows.size() + " passengers loaded.", false);
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleInsertPassenger() {
        String sql =
            "INSERT INTO passengers (first_name, last_name, date_of_birth, national_id, " +
            "                       phone_number, guardian_name, guardian_phone, " +
            "                       is_handicapped, profession) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, fieldFirstName.getText().trim());
            ps.setString(2, fieldLastName.getText().trim());
            ps.setString(3, datePickerToString(fieldDateOfBirth));
            ps.setString(4, fieldNationalId.getText().trim());
            ps.setString(5, fieldPhoneNumber.getText().trim());
            ps.setString(6, fieldGuardianName.getText().trim());
            ps.setString(7, fieldGuardianPhone.getText().trim());
            ps.setBoolean(8, checkHandicapped.isSelected());
            ps.setString(9, fieldProfession.getText().trim());
            ps.executeUpdate();
            setStatus("Passenger inserted.", false);
            handleLoadPassengers();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdatePassenger() {
        PassengerRow selected = tablePassengers.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a row first."); return; }
        String sql =
            "UPDATE passengers SET first_name=?, last_name=?, date_of_birth=?, " +
            "       national_id=?, phone_number=?, guardian_name=?, guardian_phone=?, " +
            "       is_handicapped=?, profession=? " +
            "WHERE passenger_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, fieldFirstName.getText().trim());
            ps.setString(2, fieldLastName.getText().trim());
            ps.setString(3, datePickerToString(fieldDateOfBirth));
            ps.setString(4, fieldNationalId.getText().trim());
            ps.setString(5, fieldPhoneNumber.getText().trim());
            ps.setString(6, fieldGuardianName.getText().trim());
            ps.setString(7, fieldGuardianPhone.getText().trim());
            ps.setBoolean(8, checkHandicapped.isSelected());
            ps.setString(9, fieldProfession.getText().trim());
            ps.setInt(10, selected.getPassengerId());
            ps.executeUpdate();
            setStatus("Passenger updated.", false);
            handleLoadPassengers();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleDeletePassenger() {
        PassengerRow selected = tablePassengers.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a row first."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete passenger #" + selected.getPassengerId() + "?",
            ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM passengers WHERE passenger_id=?")) {
                    ps.setInt(1, selected.getPassengerId());
                    ps.executeUpdate();
                    setStatus("Passenger deleted.", false);
                    handleLoadPassengers();
                } catch (SQLException e) {
                    showError(e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleReconnect() {
        handleLoadPassengers();
    }

    private void setStatus(String msg, boolean isError) {
        labelStatus.setText(msg);
        labelStatus.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
    }

    private void showError(String msg) {
        setStatus("Error: " + msg, true);
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }

    private String datePickerToString(DatePicker datePicker) {
        LocalDate date = datePicker.getValue();
        return date == null ? "" : date.format(DATE_FORMAT);
    }

    private String formatDate(java.sql.Date sqlDate) {
        return sqlDate == null ? "" : sqlDate.toLocalDate().format(DATE_FORMAT);
    }

    private void fillForm(PassengerRow passenger) {
        if (passenger == null) {
            return;
        }

        fieldFirstName.setText(passenger.getFirstName());
        fieldLastName.setText(passenger.getLastName());
        fieldNationalId.setText(passenger.getNationalId());
        fieldPhoneNumber.setText(passenger.getPhoneNumber());
        fieldGuardianName.setText(passenger.getGuardianName());
        fieldGuardianPhone.setText(passenger.getGuardianPhone());
        checkHandicapped.setSelected(passenger.isHandicapped());
        fieldProfession.setText(passenger.getProfession());

        String dobStr = passenger.getDateOfBirth();
        if (dobStr != null && !dobStr.isBlank()) {
            fieldDateOfBirth.setValue(LocalDate.parse(dobStr, DATE_FORMAT));
        } else {
            fieldDateOfBirth.setValue(null);
        }
    }
}