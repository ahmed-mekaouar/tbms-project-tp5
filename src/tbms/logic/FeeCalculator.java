package tbms.logic;

import java.sql.*;
import java.time.LocalDate;
import java.time.Period;

public class FeeCalculator {

    public static double calculate(Connection con, int passengerId, int tripId, int groupSize)
            throws SQLException {

        double basePrice  = getBasePrice(con, tripId);
        double[] passenger = getPassengerData(con, passengerId);
        int age           = (int) passenger[0];
        boolean handicapped = passenger[1] == 1.0;
        String profession  = getPassengerProfession(con, passengerId);

        double individualFare = basePrice;
        if      (handicapped)  individualFare = basePrice * 0.15;
        else if (age < 18)     individualFare = basePrice * 0.50;
        else if (age > 70)     individualFare = basePrice * 0.10;

        double professionalFare = Double.MAX_VALUE;
        if (profession != null && !profession.trim().isEmpty()) {
            double discount = getDiscount(con, profession);
            if (discount > 0) professionalFare = basePrice - discount;
        }

        double pairFare   = (groupSize == 2)    ? basePrice * 0.96 : Double.MAX_VALUE;
        double familyFare = (groupSize >= 4)    ? individualFare * 0.95 : Double.MAX_VALUE;

        double best = Math.min(individualFare,
                      Math.min(professionalFare,
                      Math.min(pairFare, familyFare)));

        return Math.max(0.0, best);
    }

    private static double getBasePrice(Connection con, int tripId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
            "SELECT price_per_seat FROM trips WHERE trip_id=?")) {
            ps.setInt(1, tripId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    private static double[] getPassengerData(Connection con, int passengerId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
            "SELECT date_of_birth, is_handicapped FROM passengers WHERE passenger_id=?")) {
            ps.setInt(1, passengerId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                LocalDate dob = rs.getDate("date_of_birth").toLocalDate();
                int age = Period.between(dob, LocalDate.now()).getYears();
                return new double[]{age, rs.getBoolean("is_handicapped") ? 1.0 : 0.0};
            }
        }
        return new double[]{30, 0.0};
    }

    private static String getPassengerProfession(Connection con, int passengerId)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
            "SELECT profession FROM passengers WHERE passenger_id=?")) {
            ps.setInt(1, passengerId);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString(1) : null;
        }
    }

    private static double getDiscount(Connection con, String profession) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
            "SELECT discount FROM professional_discounts WHERE LOWER(profession)=LOWER(?)")) {
            ps.setString(1, profession.trim());
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }
}