package FacultyManagementSystem;

import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            // Set Nimbus Look and Feel globally
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            e.printStackTrace();
        }

        new AdminLoginUI(); // Start with login page
    }
}
