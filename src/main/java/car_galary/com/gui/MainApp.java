

package car_galary.com.gui;

import javax.swing.SwingUtilities;

public class MainApp {

    public static void main(String[] args) {
        // Launch GUI on Event Dispatch Thread
        SwingUtilities.invokeLater(() -> {
        MainForm form = new MainForm("Car Gallery Main Form");
        form.setVisible(true);
});
    }
}
