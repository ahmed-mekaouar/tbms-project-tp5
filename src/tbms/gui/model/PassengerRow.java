package tbms.gui.model;

import javafx.beans.property.*;

public class PassengerRow {
    private final IntegerProperty passengerId   = new SimpleIntegerProperty();
    private final StringProperty  firstName     = new SimpleStringProperty();
    private final StringProperty  lastName      = new SimpleStringProperty();
    private final StringProperty  dateOfBirth   = new SimpleStringProperty();
    private final StringProperty  nationalId    = new SimpleStringProperty();
    private final StringProperty  phoneNumber   = new SimpleStringProperty();
    private final StringProperty  guardianName  = new SimpleStringProperty();
    private final StringProperty  guardianPhone = new SimpleStringProperty();
    private final BooleanProperty isHandicapped = new SimpleBooleanProperty();
    private final StringProperty  profession    = new SimpleStringProperty();

    public PassengerRow(int id, String firstName, String lastName,
                        String dateOfBirth, String nationalId,
                        String phoneNumber, String guardianName,
                        String guardianPhone, boolean isHandicapped,
                        String profession) {
        this.passengerId.set(id);
        this.firstName.set(firstName);
        this.lastName.set(lastName);
        this.dateOfBirth.set(dateOfBirth);
        this.nationalId.set(nationalId);
        this.phoneNumber.set(phoneNumber);
        this.guardianName.set(guardianName);
        this.guardianPhone.set(guardianPhone);
        this.isHandicapped.set(isHandicapped);
        this.profession.set(profession);
    }

    public int     getPassengerId()   { return passengerId.get(); }
    public String  getFirstName()     { return firstName.get(); }
    public String  getLastName()      { return lastName.get(); }
    public String  getDateOfBirth()   { return dateOfBirth.get(); }
    public String  getNationalId()    { return nationalId.get(); }
    public String  getPhoneNumber()   { return phoneNumber.get(); }
    public String  getGuardianName()  { return guardianName.get(); }
    public String  getGuardianPhone() { return guardianPhone.get(); }
    public boolean isHandicapped()    { return isHandicapped.get(); }
    public String  getProfession()    { return profession.get(); }
}