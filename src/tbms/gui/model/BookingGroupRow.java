package tbms.gui.model;

import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class BookingGroupRow {
    private final IntegerProperty groupId = new SimpleIntegerProperty();
    private final IntegerProperty tripId  = new SimpleIntegerProperty();

    public BookingGroupRow(int groupId, int tripId) {
        this.groupId.set(groupId);
        this.tripId.set(tripId);
    }

    // groupId
    public int getGroupId() {
        return groupId.get();
    }
    public void setGroupId(int value) {
        groupId.set(value);
    }
    public IntegerProperty groupIdProperty() {
        return groupId;
    }

    // tripId
    public int getTripId() {
        return tripId.get();
    }
    public void setTripId(int value) {
        tripId.set(value);
    }
    public IntegerProperty tripIdProperty() {
        return tripId;
    }
}