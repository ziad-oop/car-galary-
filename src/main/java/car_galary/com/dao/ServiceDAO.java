package car_galary.com.dao;


import car_galary.com.db.DBconnection;
import java.sql.*;
import javax.swing.table.DefaultTableModel;


public class ServiceDAO {
public static void getAll(DefaultTableModel model) {
model.setRowCount(0);
try (Connection c = DBconnection.getConnection();
Statement s = c.createStatement();
ResultSet r = s.executeQuery("SELECT * FROM services")) {
while (r.next()) {
model.addRow(new Object[]{r.getInt("service_id"), r.getString("name"), r.getDouble("price")});
}
} catch (SQLException e) { e.printStackTrace(); }
}


public static void add(String name, double price) {
try (Connection c = DBconnection.getConnection();
PreparedStatement p = c.prepareStatement(
"INSERT INTO services(name, price) VALUES (?,?)")) {
p.setString(1, name);
p.setDouble(2, price);
p.executeUpdate();
} catch (SQLException e) { e.printStackTrace(); }
}
}