package car_galary.com.gui;

import car_galary.com.db.DBconnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

// ====================== MAIN ENTRY ======================
//public class MainApp {
//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(LoginGUI::new);
//    }
//}

// ====================== LOGIN GUI ======================
//class LoginGUI extends JFrame {
//
//    private JTextField usernameField;
//    private JPasswordField passwordField;
//
//    public LoginGUI() {
//        setTitle("Login - Car Gallery");
//        setSize(400, 250);
//        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//        setLocationRelativeTo(null);
//        setLayout(new BorderLayout());
//
//        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 10));
//        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
//        formPanel.add(new JLabel("Username:"));
//        usernameField = new JTextField();
//        formPanel.add(usernameField);
//        formPanel.add(new JLabel("Password:"));
//        passwordField = new JPasswordField();
//        formPanel.add(passwordField);
//        add(formPanel, BorderLayout.CENTER);
//
//        JPanel buttonPanel = new JPanel();
//        JButton loginBtn = new JButton("Login");
//        buttonPanel.add(loginBtn);
//        add(buttonPanel, BorderLayout.SOUTH);
//
//        loginBtn.addActionListener(e -> login());
//
//        setVisible(true);
//    }
//
//    private void login() {
//        String username = usernameField.getText();
//        String password = new String(passwordField.getPassword());
//
//        if(username.isEmpty() || password.isEmpty()){
//            JOptionPane.showMessageDialog(this, "Enter username and password!", "Error", JOptionPane.ERROR_MESSAGE);
//            return;
//        }
//
//        try(Connection conn = DBconnection.getConnection();
//            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM user WHERE username=? AND password=?")) {
//            stmt.setString(1, username);
//            stmt.setString(2, password);
//            ResultSet rs = stmt.executeQuery();
//            if(rs.next()){
//                JOptionPane.showMessageDialog(this, "Login successful!");
//                new MainGUI(username);
//                this.dispose();
//            } else {
//                JOptionPane.showMessageDialog(this, "Invalid username or password!", "Error", JOptionPane.ERROR_MESSAGE);
//            }
//        } catch(SQLException e){
//            e.printStackTrace();
//        }
//    }
//}

// ====================== MAIN GUI ======================
class MainGUI extends JFrame {

    private String loggedUser;
    private JTabbedPane tabbedPane;

    private JTable customerTable, carsSaleTable, carsRentTable, servicesTable, customerServicesTable;
    private DefaultTableModel customerTableModel, carsSaleTableModel, carsRentTableModel, servicesTableModel, customerServicesTableModel;

    public MainGUI(String username) {
        this.loggedUser = username;

        setTitle("Car Gallery Management - Logged in as: " + loggedUser);
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        initCustomerTab();
        initCarsTab();
        initServicesTab();
        initCustomerServicesTab();

        add(tabbedPane);
        setVisible(true);
    }

    // ================== CUSTOMERS ==================
    private void initCustomerTab() {
        JPanel panel = new JPanel(new BorderLayout());
        customerTableModel = new DefaultTableModel(new String[]{"ID", "Name", "Phone"}, 0);
        customerTable = new JTable(customerTableModel);
        panel.add(new JScrollPane(customerTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");
        JButton assignServiceBtn = new JButton("Assign Service");
        buttons.add(addBtn); buttons.add(updateBtn); buttons.add(deleteBtn); buttons.add(refreshBtn); buttons.add(assignServiceBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addCustomer());
        updateBtn.addActionListener(e -> updateCustomer());
        deleteBtn.addActionListener(e -> deleteCustomer());
        refreshBtn.addActionListener(e -> loadCustomers());
        assignServiceBtn.addActionListener(e -> assignServiceToCustomer());

        loadCustomers();
        tabbedPane.addTab("Customers", panel);
    }

    private void loadCustomers() {
        customerTableModel.setRowCount(0);
        try(Connection conn = DBconnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM customer")) {
            while(rs.next()) {
                customerTableModel.addRow(new Object[]{rs.getInt("id"), rs.getString("name"), rs.getString("phone")});
            }
        } catch(SQLException e) { e.printStackTrace(); }
    }

    private void addCustomer() {
        JTextField name = new JTextField();
        JTextField phone = new JTextField();
        Object[] fields = {"Name:", name, "Phone:", phone};
        if(JOptionPane.showConfirmDialog(this, fields, "Add Customer", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try(Connection conn = DBconnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("INSERT INTO customer(name, phone) VALUES(?,?)")) {
                stmt.setString(1, name.getText());
                stmt.setString(2, phone.getText());
                stmt.executeUpdate();
                loadCustomers();
            } catch(SQLException e){ e.printStackTrace(); }
        }
    }

    private void updateCustomer() {
        int row = customerTable.getSelectedRow();
        if(row >= 0) {
            int id = (int) customerTable.getValueAt(row, 0);
            JTextField name = new JTextField((String) customerTable.getValueAt(row, 1));
            JTextField phone = new JTextField((String) customerTable.getValueAt(row, 2));
            Object[] fields = {"Name:", name, "Phone:", phone};
            if(JOptionPane.showConfirmDialog(this, fields, "Update Customer", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
                try(Connection conn = DBconnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement("UPDATE customer SET name=?, phone=? WHERE id=?")) {
                    stmt.setString(1, name.getText());
                    stmt.setString(2, phone.getText());
                    stmt.setInt(3, id);
                    stmt.executeUpdate();
                    loadCustomers();
                } catch(SQLException e){ e.printStackTrace(); }
            }
        } else JOptionPane.showMessageDialog(this, "Select a customer!");
    }

    private void deleteCustomer() {
        int row = customerTable.getSelectedRow();
        if(row >= 0){
            int id = (int) customerTable.getValueAt(row, 0);
            try(Connection conn = DBconnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM customer WHERE id=?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
                loadCustomers();
            } catch(SQLException e){ e.printStackTrace(); }
        } else JOptionPane.showMessageDialog(this,"Select a customer!");
    }

    private void assignServiceToCustomer(){
        int customerRow = customerTable.getSelectedRow();
        int serviceRow = servicesTable.getSelectedRow();
        if(customerRow >= 0 && serviceRow >= 0){
            int customerId = (int) customerTable.getValueAt(customerRow,0);
            int serviceId = (int) servicesTable.getValueAt(serviceRow,0);
            JTextField priceField = new JTextField(servicesTable.getValueAt(serviceRow,2).toString());
            Object[] fields = {"Price:", priceField};
            if(JOptionPane.showConfirmDialog(this, fields, "Assign Service", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION){
                try(Connection conn = DBconnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement(
                            "INSERT INTO customer_services(customer_id, service_id, service_date, price) VALUES(?,?,CURDATE(),?)")) {
                    stmt.setInt(1, customerId);
                    stmt.setInt(2, serviceId);
                    stmt.setDouble(3, Double.parseDouble(priceField.getText()));
                    stmt.executeUpdate();
                    loadCustomerServices();
                    JOptionPane.showMessageDialog(this,"Service assigned!");
                } catch(SQLException e){ e.printStackTrace(); }
            }
        } else JOptionPane.showMessageDialog(this,"Select a customer and a service!");
    }
// ================== CARS TAB ==================
private void initCarsTab() {
    JPanel panel = new JPanel(new BorderLayout());
    carsSaleTableModel = new DefaultTableModel(
            new String[]{"ID","Brand","Model","Year","Color","Price","Rental Price","Type","Status"},0);
    carsSaleTable = new JTable(carsSaleTableModel);
    panel.add(new JScrollPane(carsSaleTable), BorderLayout.CENTER);

    JPanel buttons = new JPanel();
    JButton addBtn = new JButton("Add");
    JButton updateBtn = new JButton("Update");
    JButton deleteBtn = new JButton("Delete");
    JButton refreshBtn = new JButton("Refresh");
    buttons.add(addBtn); buttons.add(updateBtn); buttons.add(deleteBtn); buttons.add(refreshBtn);
    panel.add(buttons, BorderLayout.SOUTH);

    addBtn.addActionListener(e -> addCarUnified());
    updateBtn.addActionListener(e -> updateCarUnified());
    deleteBtn.addActionListener(e -> deleteCarUnified());
    refreshBtn.addActionListener(e -> loadCarsUnified());

    loadCarsUnified();
    tabbedPane.addTab("Cars", panel);
}

// ================== LOAD CARS ==================
private void loadCarsUnified() {
    DefaultTableModel model = carsSaleTableModel;
    model.setRowCount(0);

    String sql = "SELECT * FROM car";
    try(Connection conn = DBconnection.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {

        while(rs.next()) {
            model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("brand"),
                    rs.getString("model"),
                    rs.getInt("year"),
                    rs.getString("color"),
                    rs.getDouble("price"),
                    rs.getDouble("rental_price"),
                    rs.getString("type"),
                    rs.getString("status")
            });
        }

    } catch(SQLException e) { e.printStackTrace(); }
}

// ================== ADD CAR ==================
private void addCarUnified() {
    JTextField brand = new JTextField();
    JTextField model = new JTextField();
    JTextField year = new JTextField();
    JTextField color = new JTextField();
    JTextField price = new JTextField();
    JTextField rentalPrice = new JTextField();
    JTextField type = new JTextField();
    JTextField status = new JTextField("available");

    Object[] fields = {
            "Brand:", brand,
            "Model:", model,
            "Year:", year,
            "Color:", color,
            "Price:", price,
            "Rental Price:", rentalPrice,
            "Type (sale/rent):", type,
            "Status:", status
    };

    if(JOptionPane.showConfirmDialog(this, fields, "Add Car", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
        try(Connection conn = DBconnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO car(brand, model, year, color, price, rental_price, type, status) VALUES(?,?,?,?,?,?,?,?)")) {

            stmt.setString(1, brand.getText());
            stmt.setString(2, model.getText());
            stmt.setInt(3, Integer.parseInt(year.getText()));
            stmt.setString(4, color.getText());
            stmt.setDouble(5, price.getText().isEmpty() ? 0 : Double.parseDouble(price.getText()));
            stmt.setDouble(6, rentalPrice.getText().isEmpty() ? 0 : Double.parseDouble(rentalPrice.getText()));
            stmt.setString(7, type.getText());
            stmt.setString(8, status.getText());
            stmt.executeUpdate();
            loadCarsUnified();

        } catch(SQLException e) { e.printStackTrace(); }
    }
}

// ================== UPDATE CAR ==================
private void updateCarUnified() {
    int row = carsSaleTable.getSelectedRow();
    if(row >= 0) {
        int id = (int) carsSaleTable.getValueAt(row,0);
        JTextField brand = new JTextField((String) carsSaleTable.getValueAt(row,1));
        JTextField model = new JTextField((String) carsSaleTable.getValueAt(row,2));
        JTextField year = new JTextField(carsSaleTable.getValueAt(row,3).toString());
        JTextField color = new JTextField((String) carsSaleTable.getValueAt(row,4));
        JTextField price = new JTextField(carsSaleTable.getValueAt(row,5).toString());
        JTextField rentalPrice = new JTextField(carsSaleTable.getValueAt(row,6).toString());
        JTextField type = new JTextField((String) carsSaleTable.getValueAt(row,7));
        JTextField status = new JTextField((String) carsSaleTable.getValueAt(row,8));

        Object[] fields = {
                "Brand:", brand,
                "Model:", model,
                "Year:", year,
                "Color:", color,
                "Price:", price,
                "Rental Price:", rentalPrice,
                "Type (sale/rent):", type,
                "Status:", status
        };

        if(JOptionPane.showConfirmDialog(this, fields, "Update Car", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try(Connection conn = DBconnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement(
                        "UPDATE car SET brand=?, model=?, year=?, color=?, price=?, rental_price=?, type=?, status=? WHERE id=?")) {

                stmt.setString(1, brand.getText());
                stmt.setString(2, model.getText());
                stmt.setInt(3, Integer.parseInt(year.getText()));
                stmt.setString(4, color.getText());
                stmt.setDouble(5, price.getText().isEmpty() ? 0 : Double.parseDouble(price.getText()));
                stmt.setDouble(6, rentalPrice.getText().isEmpty() ? 0 : Double.parseDouble(rentalPrice.getText()));
                stmt.setString(7, type.getText());
                stmt.setString(8, status.getText());
                stmt.setInt(9, id);
                stmt.executeUpdate();
                loadCarsUnified();

            } catch(SQLException e){ e.printStackTrace(); }
        }
    } else JOptionPane.showMessageDialog(this,"Select a car!");
}

// ================== DELETE CAR ==================
private void deleteCarUnified() {
    int row = carsSaleTable.getSelectedRow();
    if(row >= 0) {
        int id = (int) carsSaleTable.getValueAt(row,0);
        try(Connection conn = DBconnection.getConnection();
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM car WHERE id=?")) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
            loadCarsUnified();
        } catch(SQLException e){ e.printStackTrace(); }
    } else JOptionPane.showMessageDialog(this,"Select a car!");
}


    // ================== SERVICES ==================
    private void initServicesTab(){
        JPanel panel = new JPanel(new BorderLayout());
        servicesTableModel = new DefaultTableModel(new String[]{"ID","Name","Price"},0);
        servicesTable = new JTable(servicesTableModel);
        panel.add(new JScrollPane(servicesTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");
        buttons.add(addBtn); buttons.add(updateBtn); buttons.add(deleteBtn); buttons.add(refreshBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        addBtn.addActionListener(e -> addService());
        updateBtn.addActionListener(e -> updateService());
        deleteBtn.addActionListener(e -> deleteService());
        refreshBtn.addActionListener(e -> loadServices());

        loadServices();
        tabbedPane.addTab("Services", panel);
    }

    private void loadServices(){
        servicesTableModel.setRowCount(0);
        try(Connection conn = DBconnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM services")) {
            while(rs.next()){
                servicesTableModel.addRow(new Object[]{rs.getInt("service_id"), rs.getString("name"), rs.getDouble("price")});
            }
        } catch(SQLException e){ e.printStackTrace(); }
    }

    private void addService(){
        JTextField name = new JTextField();
        JTextField price = new JTextField();
        Object[] fields = {"Name:", name, "Price:", price};
        if(JOptionPane.showConfirmDialog(this, fields,"Add Service",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
            try(Connection conn = DBconnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("INSERT INTO services(name, price) VALUES(?,?)")){
                stmt.setString(1, name.getText());
                stmt.setDouble(2, Double.parseDouble(price.getText()));
                stmt.executeUpdate();
                loadServices();
            } catch(SQLException e){ e.printStackTrace(); }
        }
    }

    private void updateService(){
        int row = servicesTable.getSelectedRow();
        if(row>=0){
            int id = (int) servicesTable.getValueAt(row,0);
            JTextField name = new JTextField((String)servicesTable.getValueAt(row,1));
            JTextField price = new JTextField(servicesTable.getValueAt(row,2).toString());
            Object[] fields = {"Name:", name, "Price:", price};
            if(JOptionPane.showConfirmDialog(this, fields,"Update Service",JOptionPane.OK_CANCEL_OPTION)==JOptionPane.OK_OPTION){
                try(Connection conn = DBconnection.getConnection();
                    PreparedStatement stmt = conn.prepareStatement("UPDATE services SET name=?, price=? WHERE service_id=?")){
                    stmt.setString(1, name.getText());
                    stmt.setDouble(2, Double.parseDouble(price.getText()));
                    stmt.setInt(3, id);
                    stmt.executeUpdate();
                    loadServices();
                } catch(SQLException e){ e.printStackTrace(); }
            }
        } else JOptionPane.showMessageDialog(this,"Select a service!");
    }

    private void deleteService(){
        int row = servicesTable.getSelectedRow();
        if(row>=0){
            int id = (int) servicesTable.getValueAt(row,0);
            try(Connection conn = DBconnection.getConnection();
                PreparedStatement stmt = conn.prepareStatement("DELETE FROM services WHERE service_id=?")) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
                loadServices();
            } catch(SQLException e){ e.printStackTrace(); }
        } else JOptionPane.showMessageDialog(this,"Select a service!");
    }

    // ================== CUSTOMER SERVICES ==================
    private void initCustomerServicesTab(){
        JPanel panel = new JPanel(new BorderLayout());
        customerServicesTableModel = new DefaultTableModel(new String[]{"ID","Customer","Service","Date","Price"},0);
        customerServicesTable = new JTable(customerServicesTableModel);
        panel.add(new JScrollPane(customerServicesTable), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Refresh");
        panel.add(refreshBtn, BorderLayout.SOUTH);
        refreshBtn.addActionListener(e -> loadCustomerServices());

        loadCustomerServices();
        tabbedPane.addTab("Customer Services", panel);
    }

    private void loadCustomerServices(){
        customerServicesTableModel.setRowCount(0);
        try(Connection conn = DBconnection.getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(
                    "SELECT cs.id, c.name AS customer, s.name AS service, cs.service_date, cs.price " +
                    "FROM customer_services cs " +
                    "JOIN customer c ON cs.customer_id=c.id " +
                    "JOIN services s ON cs.service_id=s.service_id")) {
            while(rs.next()){
                customerServicesTableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("customer"),
                        rs.getString("service"),
                        rs.getDate("service_date"),
                        rs.getDouble("price")
                });
            }
        } catch(SQLException e){ e.printStackTrace(); }
    }
}
