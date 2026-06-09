package tbms.gui.model;

import javafx.beans.property.*;

public class ReservationRow {
    private final IntegerProperty reservationId = new SimpleIntegerProperty();
    private final StringProperty  passengerName  = new SimpleStringProperty();
    private final StringProperty  tripName       = new SimpleStringProperty();
    private final StringProperty  status         = new SimpleStringProperty();
    private final StringProperty  paymentStatus  = new SimpleStringProperty();
    private final DoubleProperty  amountDue      = new SimpleDoubleProperty();
    private final DoubleProperty  amountPaid     = new SimpleDoubleProperty();
    private final StringProperty  notes          = new SimpleStringProperty();
    private final StringProperty  notesEncrypted = new SimpleStringProperty();
    private final StringProperty  encPrivateReqDecrypted = new SimpleStringProperty();
    private final StringProperty  encPrivateReqRaw = new SimpleStringProperty();

    public ReservationRow(int id, String passenger, String trip,
                          String status, String payStatus,
                          double due, double paid, String notes) {
        this(id, passenger, trip, status, payStatus, due, paid, notes, "", "", "");
    }

    public ReservationRow(int id, String passenger, String trip,
                          String status, String payStatus,
                          double due, double paid, String notes, String notesEncrypted) {
        this(id, passenger, trip, status, payStatus, due, paid, notes, notesEncrypted, "", "");
    }

    public ReservationRow(int id, String passenger, String trip,
                          String status, String payStatus,
                          double due, double paid, String notes, String notesEncrypted,
                          String encPrivateReqDecrypted, String encPrivateReqRaw) {
        this.reservationId.set(id);
        this.passengerName.set(passenger);
        this.tripName.set(trip);
        this.status.set(status);
        this.paymentStatus.set(payStatus);
        this.amountDue.set(due);
        this.amountPaid.set(paid);
        this.notes.set(notes);
        this.notesEncrypted.set(notesEncrypted);
        this.encPrivateReqDecrypted.set(encPrivateReqDecrypted);
        this.encPrivateReqRaw.set(encPrivateReqRaw);
    }

    public int    getReservationId() { return reservationId.get(); }
    public String getPassengerName() { return passengerName.get(); }
    public String getTripName()      { return tripName.get(); }
    public String getStatus()        { return status.get(); }
    public String getPaymentStatus() { return paymentStatus.get(); }
    public double getAmountDue()     { return amountDue.get(); }
    public double getAmountPaid()    { return amountPaid.get(); }
    public String getNotes()         { return notes.get(); }
    public String getNotesEncrypted(){ return notesEncrypted.get(); }
    public String getEncPrivateReqDecrypted() { return encPrivateReqDecrypted.get(); }
    public String getEncPrivateReqRaw() { return encPrivateReqRaw.get(); }
}