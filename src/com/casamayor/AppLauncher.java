/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor;
import com.casamayor.ui.CasaMayorApp;
import javax.swing.*;
/**
 *
 * @author Capito
 */
public class AppLauncher {

    // Comentario: Punto de entrada; configura L&F, AA y lanza centrado.
    public static void main(String[] args) {
        // Antialias de fuentes
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        // Nimbus si está disponible
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignore) {}

        // Defaults visuales suaves sin tocar los .form
        UIManager.put("Table.showVerticalLines", Boolean.FALSE);
        UIManager.put("Table.intercellSpacing", new java.awt.Dimension(0, 0));
        UIManager.put("Button.focusPainted", Boolean.FALSE);
        UIManager.put("ToggleButton.focus", Boolean.FALSE);
        UIManager.put("TabbedPane.tabsOverlapBorder", Boolean.TRUE);

        SwingUtilities.invokeLater(() -> {
            CasaMayorApp f = new CasaMayorApp();
            f.setLocationRelativeTo(null);     // centrado
            f.setVisible(true);
        });
    }
}