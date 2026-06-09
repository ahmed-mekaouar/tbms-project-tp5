package tbms;

import java.sql.*;

public class ReservationsConsole {
    private static final String DSN = "resources/dsn1.properties";

    public static void main(String[] args) throws Exception {
        String sql =
            "select r.reservation_id, concat(p.first_name, ' ', p.last_name) passenger_name, " +
            "t.trip_name, r.status, r.payment_status, r.amount_due, r.amount_paid " +
            "from reservations r " +
            "join passengers p on p.passenger_id = r.passenger_id " +
            "join trips t on t.trip_id = r.trip_id ";

        try (Connection con = DbConnection.getConnection(DSN);
             Statement  stmt = con.createStatement();
             ResultSet  rs   = stmt.executeQuery(sql)) {

            String headerFmt = "%-6s  %-25s  %-35s  %-12s  %-16s  %10s  %10s%n";
            String rowFmt    = "%-6d  %-25s  %-35s  %-12s  %-16s  %10.3f  %10.3f%n";
            String separator = "-".repeat(125);

            System.out.printf(headerFmt, "id", "Passenger", "Trip", "Status", "Payment", "Due", "Paid");
            System.out.println(separator);

            int count = 0;
            while (rs.next()) {
                System.out.printf(rowFmt,
                    rs.getInt("reservation_id"),
                    rs.getString("passenger_name"),
                    rs.getString("trip_name"),
                    rs.getString("status"),
                    rs.getString("payment_status"),
                    rs.getDouble("amount_due"),
                    rs.getDouble("amount_paid"));
                count++;
            }

            System.out.println(separator);
            System.out.println(count + "  reservation(s) found");
        } catch (SQLException e) {
            System.err.println("Connection to DB Error: " + e.getMessage());
        }
    }
}