package com.sublimacion.ui;

import com.sublimacion.dao.ProductoDAO;
import com.sublimacion.database.DatabaseConnection;
import com.sublimacion.model.Producto;
import com.sublimacion.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ProductosPanel extends JPanel {

    private final ProductoDAO dao = new ProductoDAO();
    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField txtBuscar;
    private List<Producto> productosActuales = new ArrayList<>();

    public ProductosPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
        cargar("");
    }

    private void buildUI() {
        // ─── Barra superior ─────────────────────────────────────────
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);

        JLabel titulo = new JLabel("🖨 Productos");
        titulo.setFont(UITheme.FONT_TITLE);
        titulo.setForeground(UITheme.PRIMARY);

        JPanel busqueda = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        busqueda.setOpaque(false);
        txtBuscar = UITheme.textField();
        txtBuscar.setPreferredSize(new Dimension(220, 36));
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar producto...");
        txtBuscar.addActionListener(e -> cargar(txtBuscar.getText()));

        JButton btnBuscar   = UITheme.btnSecondary("🔍 Buscar");
        JButton btnNuevo    = UITheme.btnPrimary("+ Nuevo Producto");
        JButton btnEditar   = UITheme.btnSecondary("✏ Editar");
        JButton btnEliminar = UITheme.btnDanger("🗑 Eliminar");

        btnBuscar.addActionListener(e   -> cargar(txtBuscar.getText()));
        btnNuevo.addActionListener(e    -> abrirFormulario(null));
        btnEditar.addActionListener(e   -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());

        busqueda.add(txtBuscar); busqueda.add(btnBuscar);
        busqueda.add(Box.createHorizontalStrut(10));
        busqueda.add(btnNuevo); busqueda.add(btnEditar); busqueda.add(btnEliminar);

        top.add(titulo, BorderLayout.WEST);
        top.add(busqueda, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // ─── Tabla ──────────────────────────────────────────────────
        String[] cols = {"ID", "Categoría", "Nombre", "Precio", "Costo", "Stock", "Estado"};
        modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        UITheme.styleTable(tabla);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(45);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(110);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(80);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(6).setPreferredWidth(75);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editarSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);

        // ─── Pie ────────────────────────────────────────────────────
        JLabel lblInfo = UITheme.label("💡 Doble clic en una fila para editar");
        lblInfo.setForeground(UITheme.TEXT_SECONDARY);
        add(lblInfo, BorderLayout.SOUTH);
    }

    public void cargar(String filtro) {
        SwingWorker<List<Producto>, Void> w = new SwingWorker<>() {
            protected List<Producto> doInBackground() throws Exception {
                return filtro.isBlank() ? dao.listarTodos() : dao.buscarPorNombre(filtro);
            }
            protected void done() {
                try {
                    productosActuales = get();
                    modelo.setRowCount(0);
                    for (Producto p : productosActuales) {
                        modelo.addRow(new Object[]{
                            p.getIdProducto(),
                            p.getCategoriaNombre(),
                            p.getNombre(),
                            String.format("$%.2f", p.getPrecioBase()),
                            String.format("$%.2f", p.getCosto()),
                            p.getStock(),
                            p.isActivo() ? "✅ Activo" : "❌ Inactivo"
                        });
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(ProductosPanel.this,
                        "Error al cargar productos:\n" + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        w.execute();
    }

    private void editarSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Selecciona un producto."); return; }
        abrirFormulario(productosActuales.get(row));
    }

    private void eliminarSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Selecciona un producto."); return; }
        Producto p = productosActuales.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
            "¿Desactivar el producto \"" + p.getNombre() + "\"?",
            "Confirmar", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                dao.eliminar(p.getIdProducto());
                cargar(txtBuscar.getText());
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private void abrirFormulario(Producto prod) {
        boolean esNuevo = prod == null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            esNuevo ? "Nuevo Producto" : "Editar Producto", true);
        dlg.setSize(460, 460);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Cargar categorías
        JComboBox<String[]> cmbCat = new JComboBox<>();
        List<int[]> catIds = new ArrayList<>();
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement("SELECT id_categoria, nombre FROM Categorias WHERE activo=1 ORDER BY nombre");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbCat.addItem(new String[]{String.valueOf(rs.getInt(1)), rs.getString(2)});
                catIds.add(new int[]{rs.getInt(1)});
            }
        } catch (Exception ignored) {}
        cmbCat.setRenderer((list, value, idx, sel, focused) -> {
            String[] v = (String[]) value;
            return new JLabel(v != null ? v[1] : "");
        });

        JTextField txtNombre  = UITheme.textField();
        JTextField txtPrecio  = UITheme.textField();
        JTextField txtCosto   = UITheme.textField();
        JTextField txtStock   = UITheme.textField();
        JTextArea  txtDesc    = UITheme.textArea();
        txtDesc.setRows(3);

        if (!esNuevo) {
            txtNombre.setText(prod.getNombre());
            txtPrecio.setText(prod.getPrecioBase().toString());
            txtCosto.setText(prod.getCosto() != null ? prod.getCosto().toString() : "");
            txtStock.setText(String.valueOf(prod.getStock()));
            txtDesc.setText(prod.getDescripcion());
            // Seleccionar categoría
            for (int i = 0; i < cmbCat.getItemCount(); i++) {
                if (((String[])cmbCat.getItemAt(i))[0].equals(String.valueOf(prod.getIdCategoria()))) {
                    cmbCat.setSelectedIndex(i);
                    break;
                }
            }
        }

        // Construir formulario
        int y = 0;
        addFormRow(panel, gbc, y++, "Categoría:", cmbCat);
        addFormRow(panel, gbc, y++, "Nombre:", txtNombre);
        addFormRow(panel, gbc, y++, "Precio ($):", txtPrecio);
        addFormRow(panel, gbc, y++, "Costo ($):", txtCosto);
        addFormRow(panel, gbc, y++, "Stock:", txtStock);
        gbc.gridx = 0; gbc.gridy = y; panel.add(UITheme.label("Descripción:"), gbc);
        gbc.gridx = 1; gbc.gridy = y++;
        panel.add(new JScrollPane(txtDesc), gbc);

        // Botones
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setOpaque(false);
        JButton btnCancelar = UITheme.btnSecondary("Cancelar");
        JButton btnGuardar  = UITheme.btnPrimary(esNuevo ? "Guardar" : "Actualizar");
        btnCancelar.addActionListener(e -> dlg.dispose());
        btnGuardar.addActionListener(e -> {
            try {
                String[] catSel = (String[]) cmbCat.getSelectedItem();
                int idCat = catSel != null ? Integer.parseInt(catSel[0]) : 0;
                Producto p = esNuevo ? new Producto() : prod;
                p.setIdCategoria(idCat);
                p.setNombre(txtNombre.getText().trim());
                p.setDescripcion(txtDesc.getText().trim());
                p.setPrecioBase(new BigDecimal(txtPrecio.getText().trim()));
                p.setCosto(txtCosto.getText().isBlank() ? BigDecimal.ZERO : new BigDecimal(txtCosto.getText().trim()));
                p.setStock(Integer.parseInt(txtStock.getText().trim()));
                if (esNuevo) dao.insertar(p);
                else dao.actualizar(p);
                dlg.dispose();
                cargar(txtBuscar.getText());
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(dlg, "Precio, costo y stock deben ser números válidos.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
            }
        });
        btnPanel.add(btnCancelar); btnPanel.add(btnGuardar);
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        dlg.add(panel);
        dlg.setVisible(true);
    }

    private void addFormRow(JPanel p, GridBagConstraints gbc, int y, String label, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; gbc.weightx = 0;
        p.add(UITheme.label(label), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        p.add(comp, gbc);
    }
}
