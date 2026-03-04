package com.sublimacion.ui;

import com.sublimacion.dao.ClienteDAO;
import com.sublimacion.dao.PedidoDAO;
import com.sublimacion.dao.ProductoDAO;
import com.sublimacion.model.Cliente;
import com.sublimacion.model.DetallePedido;
import com.sublimacion.model.Pedido;
import com.sublimacion.model.Producto;
import com.sublimacion.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PedidosPanel extends JPanel {

    private final PedidoDAO    pedidoDAO  = new PedidoDAO();
    private final ClienteDAO   clienteDAO = new ClienteDAO();
    private final ProductoDAO  prodDAO    = new ProductoDAO();

    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField txtBuscar;
    private JComboBox<String> cmbFiltroEstado;
    private List<Pedido> pedidosActuales = new ArrayList<>();

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat NF = NumberFormat.getCurrencyInstance(new Locale("es","MX"));

    public PedidosPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
        cargar();
    }

    private void buildUI() {
        // ─── Barra superior ─────────────────────────────────────────
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        JLabel titulo = new JLabel("📋 Pedidos");
        titulo.setFont(UITheme.FONT_TITLE);
        titulo.setForeground(UITheme.PRIMARY);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acciones.setOpaque(false);

        txtBuscar = UITheme.textField();
        txtBuscar.setPreferredSize(new Dimension(180, 36));
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar cliente o #pedido...");
        txtBuscar.addActionListener(e -> cargar());

        String[] estados = {"Todos", Pedido.PENDIENTE, Pedido.EN_PROCESO, Pedido.LISTO, Pedido.ENTREGADO, Pedido.CANCELADO};
        cmbFiltroEstado = new JComboBox<>(estados);
        cmbFiltroEstado.setFont(UITheme.FONT_BODY);
        cmbFiltroEstado.setPreferredSize(new Dimension(130, 36));
        cmbFiltroEstado.addActionListener(e -> cargar());

        JButton btnNuevo    = UITheme.btnPrimary("+ Nuevo Pedido");
        JButton btnVer      = UITheme.btnSecondary("👁 Ver");
        JButton btnCambiarE = UITheme.btnSuccess("🔄 Estado");
        JButton btnBuscar   = UITheme.btnSecondary("🔍");

        btnBuscar.addActionListener(e   -> cargar());
        btnNuevo.addActionListener(e    -> abrirNuevoPedido());
        btnVer.addActionListener(e      -> verDetalle());
        btnCambiarE.addActionListener(e -> cambiarEstado());

        acciones.add(txtBuscar); acciones.add(btnBuscar);
        acciones.add(cmbFiltroEstado);
        acciones.add(Box.createHorizontalStrut(5));
        acciones.add(btnNuevo); acciones.add(btnVer); acciones.add(btnCambiarE);

        top.add(titulo, BorderLayout.WEST);
        top.add(acciones, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // ─── Tabla ──────────────────────────────────────────────────
        String[] cols = {"#", "Cliente", "Teléfono", "Fecha Pedido", "Entrega", "Estado", "Total", "Adelanto", "Saldo", "Ítems"};
        modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        UITheme.styleTable(tabla);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(140);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(7).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(8).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(9).setPreferredWidth(45);

        // Renderer de colores por estado
        tabla.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? UITheme.BG_CARD : UITheme.TABLE_STRIPE);
                }
                if (col == 5 && v != null) {
                    String est = v.toString().replace("⏳ ","").replace("🔧 ","")
                        .replace("✅ ","").replace("📦 ","").replace("❌ ","");
                    // Ya viene formateado con emoji
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });

        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) verDetalle();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);

        JLabel info = UITheme.label("💡 Doble clic para ver el detalle completo del pedido");
        info.setForeground(UITheme.TEXT_SECONDARY);
        add(info, BorderLayout.SOUTH);
    }

    public void cargar() {
        String filtro  = txtBuscar.getText().trim();
        String estadoF = (String) cmbFiltroEstado.getSelectedItem();

        SwingWorker<List<Pedido>, Void> w = new SwingWorker<>() {
            protected List<Pedido> doInBackground() throws Exception {
                if (!filtro.isBlank()) return pedidoDAO.buscar(filtro);
                if (!"Todos".equals(estadoF)) return pedidoDAO.listarPorEstado(estadoF);
                return pedidoDAO.listarTodos();
            }
            protected void done() {
                try {
                    pedidosActuales = get();
                    modelo.setRowCount(0);
                    for (Pedido p : pedidosActuales) {
                        modelo.addRow(new Object[]{
                            p.getIdPedido(),
                            p.getClienteNombre(),
                            p.getClienteTelefono(),
                            p.getFechaPedido() != null ? p.getFechaPedido().format(FMT) : "",
                            p.getFechaEntrega() != null ? p.getFechaEntrega().format(DateTimeFormatter.ofPattern("dd/MM/yy")) : "—",
                            UITheme.emojiEstado(p.getEstado()),
                            NF.format(p.getTotal()),
                            NF.format(p.getAdelanto()),
                            NF.format(p.getSaldo()),
                            p.getNumItems()
                        });
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(PedidosPanel.this,
                        "Error al cargar pedidos:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        w.execute();
    }

    // ─── Ver detalle de pedido ────────────────────────────────────────
    private void verDetalle() {
        int row = tabla.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Selecciona un pedido."); return; }
        Pedido p = pedidosActuales.get(row);
        try {
            Pedido completo = pedidoDAO.buscarPorId(p.getIdPedido());
            if (completo == null) return;
            mostrarDialogoDetalle(completo);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void mostrarDialogoDetalle(Pedido p) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Pedido #" + p.getIdPedido(), true);
        dlg.setSize(650, 500);
        dlg.setLocationRelativeTo(this);

        JPanel main = new JPanel(new BorderLayout(15, 15));
        main.setBackground(UITheme.BG_CARD);
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Cabecera del pedido
        JPanel info = new JPanel(new GridLayout(2, 3, 15, 8));
        info.setBackground(new Color(0xFFF3E0));
        info.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.PRIMARY_LIGHT),
            BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        infoField(info, "Cliente:",       p.getClienteNombre());
        infoField(info, "Teléfono:",      p.getClienteTelefono());
        infoField(info, "Estado:",        UITheme.emojiEstado(p.getEstado()));
        infoField(info, "Fecha Pedido:",  p.getFechaPedido() != null ? p.getFechaPedido().format(FMT) : "—");
        infoField(info, "Fecha Entrega:", p.getFechaEntrega() != null ? p.getFechaEntrega().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) : "—");
        infoField(info, "Observaciones:", p.getObservaciones() != null ? p.getObservaciones() : "");
        main.add(info, BorderLayout.NORTH);

        // Tabla de detalles
        String[] cols = {"Producto", "Personalización", "Cant.", "Precio Unit.", "Subtotal"};
        DefaultTableModel mDet = new DefaultTableModel(cols, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        JTable tDet = new JTable(mDet);
        UITheme.styleTable(tDet);
        for (DetallePedido d : p.getDetalles()) {
            mDet.addRow(new Object[]{
                d.getProductoNombre(),
                d.getPersonalizacion() != null ? d.getPersonalizacion() : "",
                d.getCantidad(),
                NF.format(d.getPrecioUnitario()),
                NF.format(d.getSubtotal())
            });
        }
        JScrollPane scroll = new JScrollPane(tDet);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        main.add(scroll, BorderLayout.CENTER);

        // Totales
        JPanel totales = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 8));
        totales.setBackground(new Color(0xFFF3E0));
        totales.setBorder(BorderFactory.createLineBorder(UITheme.PRIMARY_LIGHT));
        totalLabel(totales, "Total:", NF.format(p.getTotal()), UITheme.TEXT_PRIMARY);
        totalLabel(totales, "Adelanto:", NF.format(p.getAdelanto()), UITheme.SUCCESS);
        totalLabel(totales, "Saldo:", NF.format(p.getSaldo()),
            p.getSaldo() != null && p.getSaldo().compareTo(BigDecimal.ZERO) > 0 ? UITheme.DANGER : UITheme.SUCCESS);
        main.add(totales, BorderLayout.SOUTH);

        dlg.add(main);
        dlg.setVisible(true);
    }

    private void infoField(JPanel p, String lbl, String val) {
        JPanel f = new JPanel(new BorderLayout(3, 0));
        f.setOpaque(false);
        JLabel l = UITheme.label(lbl); l.setForeground(UITheme.TEXT_SECONDARY);
        JLabel v = UITheme.labelBold(val != null ? val : "");
        f.add(l, BorderLayout.NORTH); f.add(v, BorderLayout.CENTER);
        p.add(f);
    }

    private void totalLabel(JPanel p, String lbl, String val, Color valColor) {
        JPanel f = new JPanel(new GridLayout(2, 1));
        f.setOpaque(false);
        JLabel l = UITheme.label(lbl); l.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel v = UITheme.labelBold(val); v.setForeground(valColor);
        v.setFont(new Font("Segoe UI", Font.BOLD, 16));
        v.setHorizontalAlignment(SwingConstants.CENTER);
        f.add(l); f.add(v);
        p.add(f);
    }

    // ─── Cambiar Estado ────────────────────────────────────────────────
    private void cambiarEstado() {
        int row = tabla.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Selecciona un pedido."); return; }
        Pedido p = pedidosActuales.get(row);

        String nuevoEstado = (String) JOptionPane.showInputDialog(this,
            "Cambiar estado del pedido #" + p.getIdPedido(),
            "Cambiar Estado", JOptionPane.PLAIN_MESSAGE, null,
            Pedido.ESTADOS, p.getEstado());
        if (nuevoEstado != null) {
            try {
                pedidoDAO.actualizarEstado(p.getIdPedido(), nuevoEstado);
                cargar();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    // ─── Nuevo Pedido ─────────────────────────────────────────────────
    private void abrirNuevoPedido() {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Nuevo Pedido", true);
        dlg.setSize(750, 620);
        dlg.setLocationRelativeTo(this);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBackground(UITheme.BG_CARD);
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 15, 20));

        // ─── Cabecera formulario ────────────────────────────────────
        JPanel formTop = new JPanel(new GridLayout(2, 4, 10, 8));
        formTop.setOpaque(false);

        // Cliente
        JComboBox<Cliente> cmbCliente = new JComboBox<>();
        try { clienteDAO.listarTodos().forEach(cmbCliente::addItem); } catch (Exception ignored) {}
        cmbCliente.setFont(UITheme.FONT_BODY);

        // Fecha entrega
        JTextField txtEntrega = UITheme.textField();
        txtEntrega.setText(LocalDateTime.now().plusDays(3).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));

        // Adelanto
        JTextField txtAdelanto = UITheme.textField();
        txtAdelanto.setText("0");

        // Observaciones
        JTextField txtObs = UITheme.textField();

        addFormLabel(formTop, "Cliente *:"); formTop.add(cmbCliente);
        addFormLabel(formTop, "Entrega (dd/MM/yyyy):"); formTop.add(txtEntrega);
        addFormLabel(formTop, "Adelanto ($):"); formTop.add(txtAdelanto);
        addFormLabel(formTop, "Observaciones:"); formTop.add(txtObs);

        main.add(formTop, BorderLayout.NORTH);

        // ─── Agregar productos ──────────────────────────────────────
        JPanel addProd = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        addProd.setBackground(new Color(0xFFF3E0));
        addProd.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(UITheme.PRIMARY_LIGHT),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        JLabel lblAgregar = UITheme.labelBold("Agregar ítem:");
        JComboBox<Producto> cmbProd = new JComboBox<>();
        try { prodDAO.listarTodos().forEach(cmbProd::addItem); } catch (Exception ignored) {}
        cmbProd.setPreferredSize(new Dimension(200, 32));
        cmbProd.setFont(UITheme.FONT_BODY);

        JTextField txtCant    = UITheme.textField(); txtCant.setText("1");  txtCant.setPreferredSize(new Dimension(50, 32));
        JTextField txtPrecioItem = UITheme.textField(); txtPrecioItem.setPreferredSize(new Dimension(80, 32));
        JTextField txtPersonal = UITheme.textField();
        txtPersonal.putClientProperty("JTextField.placeholderText","Personalización (ej: nombre, foto)");
        txtPersonal.setPreferredSize(new Dimension(200, 32));

        // Auto-fill precio al cambiar producto
        cmbProd.addActionListener(e -> {
            Producto sel = (Producto) cmbProd.getSelectedItem();
            if (sel != null) txtPrecioItem.setText(sel.getPrecioBase().toString());
        });
        if (cmbProd.getItemCount() > 0) {
            Producto sel = (Producto) cmbProd.getSelectedItem();
            if (sel != null) txtPrecioItem.setText(sel.getPrecioBase().toString());
        }

        addProd.add(lblAgregar);
        addProd.add(new JLabel("Producto:")); addProd.add(cmbProd);
        addProd.add(new JLabel("Cant:")); addProd.add(txtCant);
        addProd.add(new JLabel("Precio:")); addProd.add(txtPrecioItem);
        addProd.add(new JLabel("Pers.:")); addProd.add(txtPersonal);

        JButton btnAgregar = UITheme.btnPrimary("+ Agregar");
        addProd.add(btnAgregar);

        // ─── Tabla de ítems ────────────────────────────────────────
        String[] cols = {"Producto", "Personalización", "Cantidad", "Precio", "Subtotal", ""};
        DefaultTableModel mItems = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tItems = new JTable(mItems);
        UITheme.styleTable(tItems);
        tItems.getColumnModel().getColumn(5).setPreferredWidth(50);

        List<DetallePedido> detalles = new ArrayList<>();

        JLabel lblTotal = UITheme.labelBold("Total: $0.00");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotal.setForeground(UITheme.PRIMARY);

        Runnable recalcular = () -> {
            BigDecimal tot = detalles.stream().map(DetallePedido::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            lblTotal.setText("Total: " + NF.format(tot));
        };

        btnAgregar.addActionListener(e -> {
            Producto prod = (Producto) cmbProd.getSelectedItem();
            if (prod == null) return;
            try {
                int cant = Integer.parseInt(txtCant.getText().trim());
                BigDecimal precio = new BigDecimal(txtPrecioItem.getText().trim());
                String pers = txtPersonal.getText().trim();
                DetallePedido d = new DetallePedido(prod.getIdProducto(), prod.getNombre(), cant, precio, pers);
                detalles.add(d);
                mItems.addRow(new Object[]{prod.getNombre(), pers, cant, NF.format(precio), NF.format(d.getSubtotal()), "🗑"});
                recalcular.run();
                txtPersonal.setText("");
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(dlg, "Cantidad y precio deben ser números válidos.");
            }
        });

        // Eliminar ítem con clic en columna 5
        tItems.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int row = tItems.getSelectedRow();
                int col = tItems.getSelectedColumn();
                if (col == 5 && row >= 0) {
                    detalles.remove(row);
                    mItems.removeRow(row);
                    recalcular.run();
                }
            }
        });

        JScrollPane scrollItems = new JScrollPane(tItems);
        scrollItems.setPreferredSize(new Dimension(0, 180));
        scrollItems.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));

        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setOpaque(false);
        centerPanel.add(addProd, BorderLayout.NORTH);
        centerPanel.add(scrollItems, BorderLayout.CENTER);
        main.add(centerPanel, BorderLayout.CENTER);

        // ─── Botones finales ────────────────────────────────────────
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(lblTotal, BorderLayout.WEST);
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        JButton btnCancelar = UITheme.btnSecondary("Cancelar");
        JButton btnGuardar  = UITheme.btnSuccess("💾 Guardar Pedido");
        btnCancelar.addActionListener(e -> dlg.dispose());
        btnGuardar.addActionListener(e -> {
            if (detalles.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Agrega al menos un producto al pedido.");
                return;
            }
            Cliente clienteSel = (Cliente) cmbCliente.getSelectedItem();
            if (clienteSel == null) {
                JOptionPane.showMessageDialog(dlg, "Selecciona un cliente.");
                return;
            }
            try {
                Pedido pedido = new Pedido();
                pedido.setIdCliente(clienteSel.getIdCliente());
                pedido.setObservaciones(txtObs.getText().trim());
                pedido.setAdelanto(new BigDecimal(txtAdelanto.getText().isBlank() ? "0" : txtAdelanto.getText().trim()));
                pedido.setDetalles(detalles);
                pedido.calcularTotal();

                // Parsear fecha de entrega
                try {
                    LocalDateTime entrega = LocalDateTime.parse(
                        txtEntrega.getText().trim() + " 00:00",
                        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
                    pedido.setFechaEntrega(entrega);
                } catch (Exception ignored) {}

                int id = pedidoDAO.insertar(pedido);
                JOptionPane.showMessageDialog(dlg,
                    "✅ Pedido #" + id + " guardado correctamente.\nTotal: " + NF.format(pedido.getTotal()),
                    "Éxito", JOptionPane.INFORMATION_MESSAGE);
                dlg.dispose();
                cargar();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error al guardar: " + ex.getMessage());
            }
        });
        btnPanel.add(btnCancelar); btnPanel.add(btnGuardar);
        bottom.add(btnPanel, BorderLayout.EAST);
        main.add(bottom, BorderLayout.SOUTH);

        dlg.add(main);
        dlg.setVisible(true);
    }

    private void addFormLabel(JPanel p, String text) {
        JLabel l = UITheme.label(text);
        l.setFont(UITheme.FONT_BODY);
        p.add(l);
    }
}
