package tbms.gui.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import tbms.crypto.AesEncryption;
import tbms.crypto.CertEncryption;
import tbms.gui.model.ReservationRow;
import tbms.logic.FeeCalculator;

import javax.crypto.SecretKey;
import java.net.URL;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.sql.*;
import java.util.Base64;
import java.util.ResourceBundle;

public class ReservationsController implements Initializable {

    private Connection connection;

    @FXML private TableView<ReservationRow> tableReservations;
    @FXML private TableColumn<ReservationRow, Integer> colResId;
    @FXML private TableColumn<ReservationRow, String>  colResPassenger;
    @FXML private TableColumn<ReservationRow, String>  colResTrip;
    @FXML private TableColumn<ReservationRow, String>  colResStatus;
    @FXML private TableColumn<ReservationRow, String>  colResPayStatus;
    @FXML private TableColumn<ReservationRow, Double>  colResAmountDue;
    @FXML private TableColumn<ReservationRow, Double>  colResAmountPaid;
    @FXML private TableColumn<ReservationRow, String>  colResNotes;
    @FXML private TableColumn<ReservationRow, String>  colResNotesEncrypted;
    @FXML private TableColumn<ReservationRow, String>  colResEncPrivateReqDec;
    @FXML private TableColumn<ReservationRow, String>  colResEncPrivateReqRaw;

    @FXML private TextField fieldPassengerId;
    @FXML private TextField fieldTripId;
    @FXML private TextField fieldGroupId;
    @FXML private ComboBox<String> comboStatus;
    @FXML private TextField fieldAmountDue;
    @FXML private TextField fieldNotes;
    @FXML private TextField fieldEncPrivateReq;
    @FXML private Label labelStatus;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colResId.setCellValueFactory(new PropertyValueFactory<>("reservationId"));
        colResPassenger.setCellValueFactory(new PropertyValueFactory<>("passengerName"));
        colResTrip.setCellValueFactory(new PropertyValueFactory<>("tripName"));
        colResStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colResPayStatus.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));
        colResAmountDue.setCellValueFactory(new PropertyValueFactory<>("amountDue"));
        colResAmountPaid.setCellValueFactory(new PropertyValueFactory<>("amountPaid"));
        colResNotes.setCellValueFactory(new PropertyValueFactory<>("notes"));
        colResNotesEncrypted.setCellValueFactory(new PropertyValueFactory<>("notesEncrypted"));
        colResEncPrivateReqDec.setCellValueFactory(new PropertyValueFactory<>("encPrivateReqDecrypted"));
        colResEncPrivateReqRaw.setCellValueFactory(new PropertyValueFactory<>("encPrivateReqRaw"));

        comboStatus.setItems(FXCollections.observableArrayList(
            "pending", "confirmed", "cancelled", "no_show"));
    }

    public void setConnection(Connection connection) {
        this.connection = connection;
        handleLoadReservations();
    }

    @FXML
    private void handleLoadReservations() {
        ObservableList<ReservationRow> rows = FXCollections.observableArrayList();
        String sql =
            "SELECT r.reservation_id, CONCAT(p.first_name,' ',p.last_name) AS passenger_name, " +
            "       t.trip_name, r.status, r.payment_status, r.amount_due, r.amount_paid, r.notes, r.enc_private_req " +
            "FROM reservations r " +
            "JOIN passengers p ON p.passenger_id = r.passenger_id " +
            "JOIN trips t      ON t.trip_id      = r.trip_id " +
            "ORDER BY r.reservation_id";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            SecretKey aesKey = AesEncryption.loadOrGenerateKey();
            PublicKey pubKey = CertEncryption.loadPublicKey();
            while (rs.next()) {
                String rawNotes = rs.getString("notes");
                String decNotes = "";
                if (rawNotes != null && !rawNotes.isEmpty()) {
                    if (looksEncrypted(rawNotes)) {
                        try {
                            decNotes = AesEncryption.decrypt(rawNotes, aesKey);
                        } catch (Exception e) {
                            decNotes = "[could not decrypt]";
                        }
                    } else {
                        // Backward compatibility for rows inserted before note encryption was enabled.
                        decNotes = rawNotes;
                    }
                }

                String rawReq = rs.getString("enc_private_req");
                String decReq = "";
                if (rawReq != null && !rawReq.isEmpty()) {
                    try {
                        decReq = CertEncryption.decryptWithPublicKey(rawReq, pubKey);
                    } catch (Exception e) {
                        decReq = "[could not decrypt]";
                    }
                }

                rows.add(new ReservationRow(
                    rs.getInt("reservation_id"),
                    rs.getString("passenger_name"),
                    rs.getString("trip_name"),
                    rs.getString("status"),
                    rs.getString("payment_status"),
                    rs.getDouble("amount_due"),
                    rs.getDouble("amount_paid"),
                    decNotes,
                    rawNotes == null ? "" : rawNotes,
                    decReq,
                    rawReq == null ? "" : rawReq
                ));
            }
            tableReservations.setItems(rows);
            setStatus(rows.size() + " reservations loaded.", false);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleInsertReservation() {
        String sql =
            "INSERT INTO reservations (passenger_id, trip_id, booking_group_id, status, amount_due, notes, enc_private_req) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            SecretKey aesKey = AesEncryption.loadOrGenerateKey();
            PrivateKey privKey = CertEncryption.loadPrivateKey();
            ps.setInt(1, Integer.parseInt(fieldPassengerId.getText().trim()));
            ps.setInt(2, Integer.parseInt(fieldTripId.getText().trim()));
            String gid = fieldGroupId.getText().trim();
            if (gid.isEmpty()) ps.setNull(3, Types.INTEGER);
            else ps.setInt(3, Integer.parseInt(gid));
            ps.setString(4, comboStatus.getValue() != null ? comboStatus.getValue() : "pending");
            ps.setDouble(5, Double.parseDouble(fieldAmountDue.getText().trim()));
            String plainNotes = fieldNotes.getText().trim();
            String encNotes = plainNotes.isEmpty() ? "" : AesEncryption.encrypt(plainNotes, aesKey);
            ps.setString(6, encNotes);
            String plainReq = fieldEncPrivateReq.getText().trim();
            String encReq = plainReq.isEmpty() ? "" : CertEncryption.encryptWithPrivateKey(plainReq, privKey);
            ps.setString(7, encReq);
            ps.executeUpdate();
            setStatus("Reservation inserted.", false);
            handleLoadReservations();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleUpdateReservation() {
        ReservationRow selected = tableReservations.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a row first."); return; }
        String sql =
            "UPDATE reservations SET status=?, amount_due=?, notes=? WHERE reservation_id=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            SecretKey aesKey = AesEncryption.loadOrGenerateKey();
            ps.setString(1, comboStatus.getValue() != null ? comboStatus.getValue() : selected.getStatus());
            ps.setDouble(2, Double.parseDouble(fieldAmountDue.getText().trim()));
            String plainNotes = fieldNotes.getText().trim();
            String encNotes = plainNotes.isEmpty() ? "" : AesEncryption.encrypt(plainNotes, aesKey);
            ps.setString(3, encNotes);
            ps.setInt(4, selected.getReservationId());
            ps.executeUpdate();
            setStatus("Reservation updated.", false);
            handleLoadReservations();
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    @FXML
    private void handleDeleteReservation() {
        ReservationRow selected = tableReservations.getSelectionModel().getSelectedItem();
        if (selected == null) { showError("Select a row first."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete reservation #" + selected.getReservationId() + "?",
            ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                try (PreparedStatement ps = connection.prepareStatement(
                    "DELETE FROM reservations WHERE reservation_id=?")) {
                    ps.setInt(1, selected.getReservationId());
                    ps.executeUpdate();
                    setStatus("Reservation deleted.", false);
                    handleLoadReservations();
                } catch (SQLException e) {
                    showError(e.getMessage());
                }
            }
        });
    }

    @FXML
    private void handleCalculateFee() {
        try {
            int passengerId = Integer.parseInt(fieldPassengerId.getText().trim());
            int tripId      = Integer.parseInt(fieldTripId.getText().trim());
            String groupId  = fieldGroupId.getText().trim();
            int groupSize   = groupId.isEmpty() ? 1 : getGroupSize(Integer.parseInt(groupId));
            double fee      = FeeCalculator.calculate(connection, passengerId, tripId, groupSize);
            fieldAmountDue.setText(String.format("%.3f", fee));
            setStatus("Fee calculated: " + fee + " TND", false);
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }

    private int getGroupSize(int groupId) throws SQLException {
        try (PreparedStatement ps = connection.prepareStatement(
            "SELECT COUNT(*) FROM reservations WHERE booking_group_id=?")) {
            ps.setInt(1, groupId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 1;
        }
    }

    private boolean looksEncrypted(String value) {
        try {
            byte[] decoded = Base64.getDecoder().decode(value);
            // AES-GCM payload includes a 12-byte IV plus encrypted bytes/tag.
            return decoded.length > 12;
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private void setStatus(String msg, boolean isError) {
        labelStatus.setText(msg);
        labelStatus.setStyle(isError ? "-fx-text-fill: red;" : "-fx-text-fill: green;");
    }

    private void showError(String msg) {
        setStatus("Error: " + msg, true);
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait();
    }
}
