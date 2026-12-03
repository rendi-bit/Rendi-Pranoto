package com.mycompany.rendipranoto;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.Color;
import javax.swing.UIManager;

/**
 *
 * @author LENOVO
 */
public class main {

    public static void main(String[] args) {
        try {
            // Pasang Look and Feel FlatLaf modern dengan aksen Merah Crimson
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("Table.rowHeight", 28);
            UIManager.put("Component.focusColor", new Color(220, 38, 38));
            UIManager.put("Component.focusedBorderColor", new Color(220, 38, 38));
            UIManager.put("TextComponent.selectionBackground", new Color(254, 202, 202));
            UIManager.put("ComboBox.selectionBackground", new Color(220, 38, 38));
            UIManager.put("ComboBox.selectionForeground", Color.WHITE);
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        javax.swing.SwingUtilities.invokeLater(() -> {
            javax.swing.JFrame frame = new javax.swing.JFrame("Login - Admin Warung");

            frame.setDefaultCloseOperation(
                javax.swing.JFrame.EXIT_ON_CLOSE
            );

            frame.setContentPane(new LoginFrom());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
