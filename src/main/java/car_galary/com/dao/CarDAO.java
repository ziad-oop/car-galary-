package car_galary.com.dao;


import car_galary.com.db.DBconnection;
import java.sql.*;
import javax.swing.table.DefaultTableModel;


public class CarDAO {
public static void getAll(DefaultTableModel model) {
model.setRowCount(0);
try (Connection c = DBconnection.getConnection();
Statement s = c.createStatement();
ResultSet r = s.executeQuery("SELECT * FROM car")) {
while (r.next()) {
model.addRow(new Object[]{r.getInt("id"), r.getString("brand"), r.getString("model"), r.getString("type")});
}
} catch (SQLException e) { e.printStackTrace(); }
}


public static void add(String brand, String model, String type) {
try (Connection c = DBconnection.getConnection();
PreparedStatement p = c.prepareStatement(
"INSERT INTO car(brand, model, type) VALUES (?,?,?)")) {
p.setString(1, brand);
p.setString(2, model);
p.setString(3, type);
p.executeUpdate();
} catch (SQLException e) { e.printStackTrace(); }
}
}