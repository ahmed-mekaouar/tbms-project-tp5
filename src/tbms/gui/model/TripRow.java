package tbms.gui.model;

import javafx.beans.property.*;

public class TripRow {
    private final IntegerProperty tripId = new SimpleIntegerProperty();
    private final StringProperty tripName = new SimpleStringProperty();
    private final StringProperty departureDt = new SimpleStringProperty();
    private final StringProperty returnDt = new SimpleStringProperty();
    private final StringProperty destination = new SimpleStringProperty();
    private final StringProperty status = new SimpleStringProperty();
    private final DoubleProperty pricePerSeat = new SimpleDoubleProperty();

    public TripRow(int tripId, String tripName, String departureDt, String returnDt,
                   String destination, String status, double pricePerSeat) {
        this.tripId.set(tripId);
        this.tripName.set(tripName);
        this.departureDt.set(departureDt);
        this.returnDt.set(returnDt);
        this.destination.set(destination);
        this.status.set(status);
        this.pricePerSeat.set(pricePerSeat);
    }

    public int getTripId() { return tripId.get(); }
    public String getTripName() { return tripName.get(); }
    public String getDepartureDt() { return departureDt.get(); }
    public String getReturnDt() { return returnDt.get(); }
    public String getDestination() { return destination.get(); }
    public String getStatus() { return status.get(); }
    public double getPricePerSeat() { return pricePerSeat.get(); }
}