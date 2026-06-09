package tbms.gui.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import tbms.gui.model.BookingGroupRow;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class BookingGroupsController implements Initializable {

    private Connection connection;

    @FXML private TableView<BookingGroupRow> tableBookingGroups;
    @FXML private TableColumn<BookingGroupRow, Integer> colGroupId;
    @FXML private TableColumn<BookingGroupRow, Integer> colTripId;

    @FXML private TextField fieldGroupId;
    @FXML private TextField fieldTripId;
    @FXML private Label labelStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colGroupId.setCellValueFactory(new PropertyValueFactory<>("groupId"));
        colTripId.setCellValueFactory(new PropertyValueFactory<>("tripId"));
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
        handleLoadGroups();
    }

    @FXML
    private void handleLoadGroups() {
        ObservableList<BookingGroupRow> rows = FXCollections.observableArrayList();
        String sql = "SELECT group_id, trip_id FROM booking_groups ORDER BY group_id";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                rows.add(new BookingGroupRow(
                    rs.getInt("group_id"),
                    rs.getInt("trip_id")
                ));
            }
            tableBookingGroups.setItems(rows);
            setStatus(rows.size() + " groups loaded.", false);
        } catch (SQLException e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleInsertGroup() {
        String groupIdText = fieldGroupId.getText().trim();
        String tripIdText  = fieldTripId.getText().trim();

        if (tripIdText.isEmpty()) {
            showError("Trip ID is required.");
            return;
        }

        String sql;
        boolean hasGroupId = !groupIdText.isEmpty();
        if (hasGroupId) {
            sql = "INSERT INTO booking_groups (group_id, trip_id) VALUES (?, ?)";
        } else {
            sql = "INSERT INTO booking_groups (trip_id) VALUES (?)";
        }

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            if (hasGroupId) {
                ps.setInt(1, Integer.parseInt(groupIdText));
                ps.setInt(2, Integer.parseInt(tripIdText));
            } else {
                ps.setInt(1, Integer.parseInt(tripIdText));
            }
            ps.executeUpdate();
            setStatus("Group inserted.", false);
            handleLoadGroups();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdateGroup() {
        BookingGroupRow selected = tableBookingGroups.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a row first.");
            return;
        }

        String tripIdText = fieldTripId.getText().trim();
        if (tripIdText.isEmpty()) {
            showError("Trip ID cannot be empty.");
            return;
        }

        String sql = "UPDATE booking_groups SET trip_id = ? WHERE group_id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, Integer.parseInt(tripIdText));
            ps.setInt(2, selected.getGroupId());
            ps.executeUpdate();
            setStatus("Group updated.", false);
            handleLoadGroups();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleDeleteGroup() {
        BookingGroupRow selected = tableBookingGroups.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a row first.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete group #" + selected.getGroupId() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try (PreparedStatement ps = connection.prepareStatement(
                        "DELETE FROM booking_groups WHERE group_id = ?")) {
                    ps.setInt(1, selected.getGroupId());
                    ps.executeUpdate();
                    setStatus("Group deleted.", false);
                    handleLoadGroups();
                } catch (SQLException e) {
                    showError(e.getMessage());
                }
            }
        });
    }

    // ---------- helper methods ----------

    private void setStatus(String msg, boolean isError) {
        labelStatus.setText(msg);
        labelStatus.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
    }

    private void showError(String msg) {
        setStatus("Error: " + msg, true);
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}