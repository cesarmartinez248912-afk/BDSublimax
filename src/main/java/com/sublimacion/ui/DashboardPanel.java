package com.sublimacion.ui;

import com.sublimacion.dao.ClienteDAO;
import com.sublimacion.dao.PedidoDAO;
import com.sublimacion.dao.ProductoDAO;
import com.sublimacion.model.Pedido;
import com.sublimacion.util.UITheme;

import javax.swing.*;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel {

    private final PedidoDAO pedidoDAO = new PedidoDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    private JLabel lblPendientes, lblEnProceso, lblListos, lblVentasMes;
    private JLabel lblClientes, lblProductos;
    private JPanel panelPedidosRecientes;

    public DashboardPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(UITheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));
        buildUI();
        cargarDatos();
    }

    private void buildUI() {
        // ─── Encabezado ─────────────────────────────────────────────
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel titulo = new JLabel("🎨 Panel de Control");
        titulo.setFont(UITheme.FONT_TITLE);
        titulo.setForeground(UITheme.PRIMARY);
        JLabel subtitulo = new JLabel("Resumen de tu tienda de sublimación");
        subtitulo.setFont(UITheme.FONT_BODY);
        subtitulo.setForeground(UITheme.TEXT_SECONDARY);
        JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 2));
        headerText.setOpaque(false);
        headerText.add(titulo);
        headerText.add(subtitulo);
        header.add(headerText, BorderLayout.WEST);

        JButton btnRefrescar = UITheme.btnSecondary("🔄 Actualizar");
        btnRefrescar.addActionListener(e -> cargarDatos());
        header.add(btnRefrescar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // ─── Contenido central ──────────────────────────────────────
        JPanel centro = new JPanel(new BorderLayout(20, 20));
        centro.setOpaque(false);

        // Tarjetas de estadísticas
        JPanel gridStats = new JPanel(new GridLayout(2, 3, 15, 15));
        gridStats.setOpaque(false);

        lblPendientes  = addStatCard(gridStats, "⏳", "Pendientes",   "0", UITheme.WARNING);
        lblEnProceso   = addStatCard(gridStats, "🔧", "En Proceso",   "0", UITheme.INFO);
        lblListos      = addStatCard(gridStats, "✅", "Listos",        "0", UITheme.SUCCESS);
        lblVentasMes   = addStatCard(gridStats, "💰", "Ventas del Mes","$0", UITheme.PRIMARY);
        lblClientes    = addStatCard(gridStats, "👥", "Clientes",      "0", new Color(0x9C27B0));
        lblProductos   = addStatCard(gridStats, "🖨", "Productos",     "0", new Color(0x009688));

        centro.add(gridStats, BorderLayout.NORTH);

        // Pedidos recientes
        JPanel seccionRecientes = new JPanel(new BorderLayout(0, 10));
        seccionRecientes.setOpaque(false);
        JLabel lblTituloRecientes = UITheme.labelBold("📋 Pedidos Recientes");
        lblTituloRecientes.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        seccionRecientes.add(lblTituloRecientes, BorderLayout.NORTH);

        panelPedidosRecientes = new JPanel();
        panelPedidosRecientes.setLayout(new BoxLayout(panelPedidosRecientes, BoxLayout.Y_AXIS));
        panelPedidosRecientes.setOpaque(false);
        JScrollPane scroll = new JScrollPane(panelPedidosRecientes);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        seccionRecientes.add(scroll, BorderLayout.CENTER);

        centro.add(seccionRecientes, BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    private JLabel addStatCard(JPanel parent, String icon, String title, String val, Color color) {
        JPanel card = new JPanel(new BorderLayout(10, 5));
        card.setBackground(UITheme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        top.setOpaque(false);
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UITheme.FONT_HEADING);
        titleLabel.setForeground(color);
        top.add(iconLabel);
        top.add(titleLabel);

        JLabel valueLabel = new JLabel(val);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);

        card.add(top, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        parent.add(card);
        return valueLabel;
    }

    public void cargarDatos() {
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            int pendientes, enProceso, listos, clientes, productos;
            double ventasMes;
            List<Pedido> recientes;

            @Override
            protected Void doInBackground() throws Exception {
                pendientes = pedidoDAO.contarPorEstado(Pedido.PENDIENTE);
                enProceso  = pedidoDAO.contarPorEstado(Pedido.EN_PROCESO);
                listos     = pedidoDAO.contarPorEstado(Pedido.LISTO);
                ventasMes  = pedidoDAO.totalVentasMes();
                clientes   = clienteDAO.contarTotal();
                productos  = productoDAO.contarTotal();
                recientes  = pedidoDAO.listarTodos();
                if (recientes.size() > 8) recientes = recientes.subList(0, 8);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    lblPendientes.setText(String.valueOf(pendientes));
                    lblEnProceso.setText(String.valueOf(enProceso));
                    lblListos.setText(String.valueOf(listos));
                    NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));
                    lblVentasMes.setText(nf.format(ventasMes));
                    lblClientes.setText(String.valueOf(clientes));
                    lblProductos.setText(String.valueOf(productos));
                    renderPedidosRecientes(recientes);
                } catch (Exception e) {
                    // Modo demo sin BD
                    lblPendientes.setText("—");
                    lblEnProceso.setText("—");
                    lblListos.setText("—");
                    lblVentasMes.setText("—");
                    lblClientes.setText("—");
                    lblProductos.setText("—");
                }
            }
        };
        worker.execute();
    }

    private void renderPedidosRecientes(List<Pedido> pedidos) {
        panelPedidosRecientes.removeAll();
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("es", "MX"));

        for (Pedido p : pedidos) {
            JPanel row = new JPanel(new BorderLayout(10, 0));
            row.setBackground(UITheme.BG_CARD);
            row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, UITheme.colorEstado(p.getEstado())),
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(UITheme.BORDER_COLOR, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
                )
            ));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 55));

            JLabel lblId = UITheme.labelBold("#" + p.getIdPedido());
            lblId.setPreferredSize(new Dimension(55, 20));
            lblId.setForeground(UITheme.PRIMARY);

            JLabel lblCliente = UITheme.label(p.getClienteNombre() + " · " + p.getNumItems() + " ítem(s)");
            JLabel lblEstado = UITheme.label(UITheme.emojiEstado(p.getEstado()));
            lblEstado.setForeground(UITheme.colorEstado(p.getEstado()));
            JLabel lblTotal = UITheme.labelBold(nf.format(p.getTotal()));

            row.add(lblId, BorderLayout.WEST);
            row.add(lblCliente, BorderLayout.CENTER);
            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
            right.setOpaque(false);
            right.add(lblEstado);
            right.add(lblTotal);
            row.add(right, BorderLayout.EAST);

            panelPedidosRecientes.add(row);
            panelPedidosRecientes.add(Box.createVerticalStrut(6));
        }

        if (pedidos.isEmpty()) {
            JLabel empty = UITheme.label("No hay pedidos todavía. ¡Crea el primero!");
            empty.setForeground(UITheme.TEXT_SECONDARY);
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            panelPedidosRecientes.add(empty);
        }

        panelPedidosRecientes.revalidate();
        panelPedidosRecientes.repaint();
    }
}
