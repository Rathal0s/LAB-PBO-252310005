package com.smartroute;

import com.smartroute.config.Database;
import com.smartroute.service.AuthService;
import com.smartroute.ui.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class App {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai look and feel bawaan
        }
        try {
            Database.init();
            new AuthService().ensureDefaultUser();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Tidak dapat terhubung / menyiapkan database:\n" + ex.getMessage()
                  + "\n\nPeriksa host, port, user, dan password di db.properties.",
                    "Error Database", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
