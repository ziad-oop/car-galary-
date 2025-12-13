package car_galary.com.dao;


import car_galary.com.db.DBconnection;
import java.sql.*;
import javax.swing.table.DefaultTableModel;


public class CustomerDAO {


public static void getAll(DefaultTableModel model) {
try (Connection c = DBconnection.getConnection();
Statement s = c.createStatement();
ResultSet r = s.executeQuery("SELECT * FROM customer")) {
while (r.next()) {
model.addRow(new Object[]{r.getInt("id"), r.getString("name"), r.getString("phone")});
}
} catch (SQLException e) { e.printStackTrace(); }
}


public static void add(String name, String phone) {
try (Connection c = DBconnection.getConnection();
PreparedStatement p = c.prepareStatement(
"INSERT INTO customer(name, phone) VALUES (?,?)")) {
p.setString(1, name);
p.setString(2, phone);
p.executeUpdate();
} catch (SQLException e) { e.printStackTrace(); }
}


public static void delete(int id) {
try (Connection c = DBconnection.getConnection();
PreparedStatement p = c.prepareStatement("DELETE FROM customer WHERE id=?")) {
p.setInt(1, id);
p.executeUpdate();
} catch (SQLException e) { e.printStackTrace(); }
}
}