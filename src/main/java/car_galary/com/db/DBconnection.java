package car_galary.com.db;

import java.sql.*;

public class DBconnection {

    private static final String URL = "jdbc:mysql://localhost:3306/DB_CAR";
    private static final String USER = "root";
    private static final String PASS = "root";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // ================= SELECT =================
    public static ResultSet executeQuery(String sql, Object... params) {
        try {
            Connection con = getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            return ps.executeQuery();

        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    // ================= INSERT / UPDATE / DELETE =================
    public static int executeUpdate(String sql, Object... params) {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            return ps.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            return -1;
        }
    }
}

//
//SELECT example
//ResultSet rs = DB.executeQuery(
//    "SELECT * FROM cars_for_rent WHERE available = ?",
//    true
//);
//
//while (rs.next()) {
//    System.out.println(rs.getString("brand"));
//}

//
//INSERT example
//DB.executeUpdate(
//    "INSERT INTO rental_history (customer_name, service_date, service_cost) VALUES (?, ?, ?)",
//    "Ahmed Ali", "2025-12-16", 250.00
//);


//
//DB.executeUpdate(
//    "UPDATE cars_for_rent SET available = ? WHERE car_id = ?",
//    false, 3
//);