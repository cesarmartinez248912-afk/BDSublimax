package com.sublimacion;

import com.formdev.flatlaf.FlatLightLaf;
import com.sublimacion.ui.MainFrame;

import javax.swing.*;
import java.awt.*;

/**
 * SubliStore — Sistema de Gestión para Tienda de Sublimación
 *
 * Requisitos previos:
 *  1. SQL Server instalado y corriendo
 *  2. Ejecutar sql/schema.sql en SQL Server Management Studio
 *  3. Configurar credenciales en DatabaseConnection.java
 *  4. mvn package → ejecutar el JAR
 */
public class Main {

    public static void main(String[] args) {
        // Aplicar tema moderno FlatLaf
        try {
            FlatLightLaf.setup();
            UIManager.put("Button.arc", 6);
            UIManager.put("Component.arc", 6);
            UIManager.put("TextComponent.arc", 6);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 8);
            UIManager.put("Table.rowHeight", 36);
            UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 13));
        } catch (Exception e) {
            // Fallback al tema del sistema
            try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
            catch (Exception ignored) {}
        }

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
