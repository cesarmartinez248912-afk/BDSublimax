package com.sublimacion.util;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;

/**
 * Tema visual centralizado para SubliStore.
 * Paleta: Coral/Naranja cálido + Blanco + Gris oscuro
 */
public class UITheme {

    // ─── COLORES PRINCIPALES ────────────────────────────────────────
    public static final Color PRIMARY        = new Color(0xFF5722);  // Deep Orange
    public static final Color PRIMARY_DARK   = new Color(0xBF360C);
    public static final Color PRIMARY_LIGHT  = new Color(0xFF8A65);
    public static final Color ACCENT         = new Color(0xFF9800);  // Amber
    public static final Color SUCCESS        = new Color(0x4CAF50);
    public static final Color WARNING        = new Color(0xFFC107);
    public static final Color DANGER         = new Color(0xF44336);
    public static final Color INFO           = new Color(0x2196F3);

    // ─── NEUTROS ────────────────────────────────────────────────────
    public static final Color BG_MAIN        = new Color(0xFAFAFA);
    public static final Color BG_SIDEBAR     = new Color(0x1A1A2E);
    public static final Color BG_CARD        = Color.WHITE;
    public static final Color TEXT_PRIMARY   = new Color(0x212121);
    public static final Color TEXT_SECONDARY = new Color(0x757575);
    public static final Color BORDER_COLOR   = new Color(0xE0E0E0);
    public static final Color TABLE_HEADER   = new Color(0xFF5722);
    public static final Color TABLE_STRIPE   = new Color(0xFFF3E0);

    // ─── TIPOGRAFÍA ─────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD,   22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD,   15);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN,  13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN,  11);
    public static final Font FONT_BUTTON  = new Font("Segoe UI", Font.BOLD,   12);
    public static final Font FONT_MONO    = new Font("Consolas",  Font.PLAIN,  13);

    // ─── BOTONES ────────────────────────────────────────────────────
    public static JButton btnPrimary(String text) {
        return styledButton(text, PRIMARY, Color.WHITE);
    }

    public static JButton btnSuccess(String text) {
        return styledButton(text, SUCCESS, Color.WHITE);
    }

    public static JButton btnDanger(String text) {
        return styledButton(text, DANGER, Color.WHITE);
    }

    public static JButton btnSecondary(String text) {
        return styledButton(text, new Color(0xEEEEEE), TEXT_PRIMARY);
    }

    private static JButton styledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFont(FONT_BUTTON);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 20, 36));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            Color originalBg = bg;
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(bg.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(originalBg);
            }
        });
        return btn;
    }

    // ─── CAMPOS DE TEXTO ────────────────────────────────────────────
    public static JTextField textField() {
        JTextField tf = new JTextField();
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        tf.setPreferredSize(new Dimension(200, 36));
        return tf;
    }

    public static JTextArea textArea() {
        JTextArea ta = new JTextArea(3, 20);
        ta.setFont(FONT_BODY);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        return ta;
    }

    // ─── ETIQUETAS ──────────────────────────────────────────────────
    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_BODY);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    public static JLabel labelBold(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT_HEADING);
        l.setForeground(TEXT_PRIMARY);
        return l;
    }

    // ─── BADGES DE ESTADO ───────────────────────────────────────────
    public static Color colorEstado(String estado) {
        return switch (estado) {
            case "PENDIENTE"   -> WARNING;
            case "EN_PROCESO"  -> INFO;
            case "LISTO"       -> SUCCESS;
            case "ENTREGADO"   -> new Color(0x4CAF50);
            case "CANCELADO"   -> DANGER;
            default            -> TEXT_SECONDARY;
        };
    }

    public static String emojiEstado(String estado) {
        return switch (estado) {
            case "PENDIENTE"   -> "⏳ Pendiente";
            case "EN_PROCESO"  -> "🔧 En Proceso";
            case "LISTO"       -> "✅ Listo";
            case "ENTREGADO"   -> "📦 Entregado";
            case "CANCELADO"   -> "❌ Cancelado";
            default            -> estado;
        };
    }

    // ─── PANELES ────────────────────────────────────────────────────
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        return p;
    }

    // ─── TABLA ──────────────────────────────────────────────────────
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.getTableHeader().setFont(FONT_HEADING);
        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.setSelectionBackground(new Color(0xFFE0B2));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setDefaultRenderer(Object.class, new StripedTableRenderer());
    }

    // ─── RENDERER RAYAS ─────────────────────────────────────────────
    static class StripedTableRenderer extends javax.swing.table.DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (!isSelected) {
                c.setBackground(row % 2 == 0 ? BG_CARD : TABLE_STRIPE);
            }
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            return c;
        }
    }
}
