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
        }
    }

    private static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    // selliction
    public static ResultSet executeQuery(String sql, Object... params) {
        try {
            Connection con = getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            return ps.executeQuery();

        } catch (SQLException e) {
            return null;
        }
    }

    // operations
    public static int executeUpdate(String sql, Object... params) {
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            return ps.executeUpdate();

        } catch (SQLException e) {
            return -1;
        }
    }
}
