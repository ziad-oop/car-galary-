package car_galary.com.gui;

import javax.swing.SwingUtilities;

/**
 * Main entry point for Car Gallery application
 */
public class MainApp {

    public static void main(String[] args) {
        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });
    }
}
