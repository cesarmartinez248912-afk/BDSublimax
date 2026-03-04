package com.sublimacion.ui;

import com.sublimacion.database.DatabaseConnection;
import com.sublimacion.util.UITheme;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private JPanel contenido;
    private DashboardPanel dashboardPanel;
    private ProductosPanel productosPanel;
    private ClientesPanel clientesPanel;
    private PedidosPanel pedidosPanel;

    private JButton btnActivo = null;

    public MainFrame() {
        setTitle("SubliStore — Gestión de Tienda de Sublimación");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1200, 720);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        buildUI();
        mostrarPanel("dashboard");
    }

    private void buildUI() {
        // ─── Sidebar ─────────────────────────────────────────────────
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UITheme.BG_SIDEBAR);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // Logo
        JPanel logo = new JPanel(new BorderLayout());
        logo.setBackground(UITheme.PRIMARY);
        logo.setMaximumSize(new Dimension(220, 80));
        logo.setPreferredSize(new Dimension(220, 80));
        logo.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel logoIcon = new JLabel("🎨");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 30));
        JPanel logoText = new JPanel(new GridLayout(2, 1));
        logoText.setOpaque(false);
        JLabel logoName = new JLabel("SubliStore");
        logoName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        logoName.setForeground(Color.WHITE);
        JLabel logoSub = new JLabel("Gestión de sublimación");
        logoSub.setFont(UITheme.FONT_SMALL);
        logoSub.setForeground(new Color(0xFFCCBC));
        logoText.add(logoName);
        logoText.add(logoSub);
        logo.add(logoIcon, BorderLayout.WEST);
        logo.add(logoText, BorderLayout.CENTER);
        sidebar.add(logo);

        // Separador
        sidebar.add(Box.createVerticalStrut(20));

        // Navegación
        JLabel lblNav = new JLabel("MENÚ PRINCIPAL");
        lblNav.setFont(UITheme.FONT_SMALL);
        lblNav.setForeground(new Color(0x78909C));
        lblNav.setBorder(BorderFactory.createEmptyBorder(0, 20, 8, 0));
        lblNav.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(lblNav);

        btnActivo = null;
        JButton btnDash     = navBtn("🏠", "Dashboard",   "dashboard");
        JButton btnPedidos  = navBtn("📋", "Pedidos",      "pedidos");
        JButton btnClientes = navBtn("👥", "Clientes",     "clientes");
        JButton btnProd     = navBtn("🖨",  "Productos",    "productos");
        sidebar.add(btnDash);
        sidebar.add(btnPedidos);
        sidebar.add(btnClientes);
        sidebar.add(btnProd);

        // ─── Sección estado DB ───────────────────────────────────────
        sidebar.add(Box.createVerticalGlue());
        JPanel dbStatus = new JPanel(new BorderLayout(8, 0));
        dbStatus.setOpaque(false);
        dbStatus.setMaximumSize(new Dimension(220, 50));
        dbStatus.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 12));

        boolean dbOk = DatabaseConnection.testConnection();
        JLabel dbIcon = new JLabel(dbOk ? "🟢" : "🔴");
        dbIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
        JLabel dbLabel = new JLabel(dbOk ? "BD Conectada" : "Sin conexión BD");
        dbLabel.setFont(UITheme.FONT_SMALL);
        dbLabel.setForeground(dbOk ? new Color(0xA5D6A7) : new Color(0xEF9A9A));
        dbStatus.add(dbIcon, BorderLayout.WEST);
        dbStatus.add(dbLabel, BorderLayout.CENTER);
        sidebar.add(dbStatus);

        add(sidebar, BorderLayout.WEST);

        // ─── Área de contenido ───────────────────────────────────────
        contenido = new JPanel(new CardLayout());
        contenido.setBackground(UITheme.BG_MAIN);

        dashboardPanel = new DashboardPanel();
        pedidosPanel   = new PedidosPanel();
        clientesPanel  = new ClientesPanel();
        productosPanel = new ProductosPanel();

        contenido.add(dashboardPanel, "dashboard");
        contenido.add(pedidosPanel,   "pedidos");
        contenido.add(clientesPanel,  "clientes");
        contenido.add(productosPanel, "productos");

        add(contenido, BorderLayout.CENTER);

        // Activar primer botón
        activarBtn(btnDash);
    }

    private JButton navBtn(String icon, String label, String panelId) {
        JButton btn = new JButton(icon + "  " + label);
        btn.setFont(UITheme.FONT_BUTTON);
        btn.setForeground(new Color(0xB0BEC5));
        btn.setBackground(UITheme.BG_SIDEBAR);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(220, 48));
        btn.setPreferredSize(new Dimension(220, 48));
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 15));

        btn.addActionListener(e -> {
            mostrarPanel(panelId);
            activarBtn(btn);
        });

        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (btn != btnActivo) btn.setBackground(new Color(0x2D2D4E));
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                if (btn != btnActivo) btn.setBackground(UITheme.BG_SIDEBAR);
            }
        });
        return btn;
    }

    private void activarBtn(JButton btn) {
        if (btnActivo != null) {
            btnActivo.setBackground(UITheme.BG_SIDEBAR);
            btnActivo.setForeground(new Color(0xB0BEC5));
        }
        btn.setBackground(UITheme.PRIMARY);
        btn.setForeground(Color.WHITE);
        btnActivo = btn;
    }

    private void mostrarPanel(String id) {
        CardLayout cl = (CardLayout) contenido.getLayout();
        cl.show(contenido, id);
        // Refrescar dashboard al regresar
        if ("dashboard".equals(id)) dashboardPanel.cargarDatos();
        if ("pedidos".equals(id))   pedidosPanel.cargar();
    }
}
