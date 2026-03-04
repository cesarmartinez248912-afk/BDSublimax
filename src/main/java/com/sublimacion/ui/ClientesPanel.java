package com.sublimacion.ui;

import com.sublimacion.dao.ClienteDAO;
import com.sublimacion.model.Cliente;
import com.sublimacion.util.UITheme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class ClientesPanel extends JPanel {

    private final ClienteDAO dao = new ClienteDAO();
    private JTable tabla;
    private DefaultTableModel modelo;
    private JTextField txtBuscar;
    private List<Cliente> clientesActuales = new ArrayList<>();

    public ClientesPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UITheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        buildUI();
        cargar("");
    }

    private void buildUI() {
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);

        JLabel titulo = new JLabel("👥 Clientes");
        titulo.setFont(UITheme.FONT_TITLE);
        titulo.setForeground(UITheme.PRIMARY);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        txtBuscar = UITheme.textField();
        txtBuscar.setPreferredSize(new Dimension(220, 36));
        txtBuscar.putClientProperty("JTextField.placeholderText", "Buscar por nombre o teléfono...");
        txtBuscar.addActionListener(e -> cargar(txtBuscar.getText()));

        JButton btnBuscar   = UITheme.btnSecondary("🔍");
        JButton btnNuevo    = UITheme.btnPrimary("+ Nuevo Cliente");
        JButton btnEditar   = UITheme.btnSecondary("✏ Editar");
        JButton btnEliminar = UITheme.btnDanger("🗑");

        btnBuscar.addActionListener(e   -> cargar(txtBuscar.getText()));
        btnNuevo.addActionListener(e    -> abrirFormulario(null));
        btnEditar.addActionListener(e   -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());

        acciones.add(txtBuscar); acciones.add(btnBuscar);
        acciones.add(Box.createHorizontalStrut(10));
        acciones.add(btnNuevo); acciones.add(btnEditar); acciones.add(btnEliminar);

        top.add(titulo, BorderLayout.WEST);
        top.add(acciones, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        String[] cols = {"ID", "Nombre", "Apellido", "Teléfono", "Email", "Dirección"};
        modelo = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        UITheme.styleTable(tabla);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(100);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(160);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(200);
        tabla.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editarSeleccionado();
            }
        });

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createLineBorder(UITheme.BORDER_COLOR));
        add(scroll, BorderLayout.CENTER);

        JLabel lblInfo = UITheme.label("💡 Doble clic para editar un cliente");
        lblInfo.setForeground(UITheme.TEXT_SECONDARY);
        add(lblInfo, BorderLayout.SOUTH);
    }

    public void cargar(String filtro) {
        SwingWorker<List<Cliente>, Void> w = new SwingWorker<>() {
            protected List<Cliente> doInBackground() throws Exception {
                return filtro.isBlank() ? dao.listarTodos() : dao.buscar(filtro);
            }
            protected void done() {
                try {
                    clientesActuales = get();
                    modelo.setRowCount(0);
                    for (Cliente c : clientesActuales) {
                        modelo.addRow(new Object[]{
                            c.getIdCliente(), c.getNombre(), c.getApellido(),
                            c.getTelefono(), c.getEmail(), c.getDireccion()
                        });
                    }
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(ClientesPanel.this,
                        "Error al cargar clientes:\n" + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        };
        w.execute();
    }

    private void editarSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Selecciona un cliente."); return; }
        abrirFormulario(clientesActuales.get(row));
    }

    private void eliminarSeleccionado() {
        int row = tabla.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Selecciona un cliente."); return; }
        Cliente c = clientesActuales.get(row);
        int ok = JOptionPane.showConfirmDialog(this,
            "¿Eliminar a " + c.getNombreCompleto() + "?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            try { dao.eliminar(c.getIdCliente()); cargar(""); }
            catch (Exception e) { JOptionPane.showMessageDialog(this, "Error: " + e.getMessage()); }
        }
    }

    private void abrirFormulario(Cliente cliente) {
        boolean esNuevo = cliente == null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            esNuevo ? "Nuevo Cliente" : "Editar Cliente", true);
        dlg.setSize(420, 380);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UITheme.BG_CARD);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);

        JTextField txtNombre    = UITheme.textField();
        JTextField txtApellido  = UITheme.textField();
        JTextField txtTelefono  = UITheme.textField();
        JTextField txtEmail     = UITheme.textField();
        JTextField txtDireccion = UITheme.textField();

        if (!esNuevo) {
            txtNombre.setText(cliente.getNombre());
            txtApellido.setText(cliente.getApellido());
            txtTelefono.setText(cliente.getTelefono());
            txtEmail.setText(cliente.getEmail());
            txtDireccion.setText(cliente.getDireccion());
        }

        int y = 0;
        addRow(panel, gbc, y++, "Nombre *:", txtNombre);
        addRow(panel, gbc, y++, "Apellido *:", txtApellido);
        addRow(panel, gbc, y++, "Teléfono:", txtTelefono);
        addRow(panel, gbc, y++, "Email:", txtEmail);
        addRow(panel, gbc, y++, "Dirección:", txtDireccion);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botones.setOpaque(false);
        JButton btnCancelar = UITheme.btnSecondary("Cancelar");
        JButton btnGuardar  = UITheme.btnPrimary(esNuevo ? "Guardar" : "Actualizar");
        btnCancelar.addActionListener(e -> dlg.dispose());
        btnGuardar.addActionListener(e -> {
            String nom = txtNombre.getText().trim();
            String ape = txtApellido.getText().trim();
            if (nom.isEmpty() || ape.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Nombre y Apellido son obligatorios.");
                return;
            }
            try {
                Cliente c = esNuevo ? new Cliente() : cliente;
                c.setNombre(nom);
                c.setApellido(ape);
                c.setTelefono(txtTelefono.getText().trim());
                c.setEmail(txtEmail.getText().trim());
                c.setDireccion(txtDireccion.getText().trim());
                if (esNuevo) dao.insertar(c);
                else dao.actualizar(c);
                dlg.dispose();
                cargar(txtBuscar.getText());
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, "Error: " + ex.getMessage());
            }
        });
        botones.add(btnCancelar); botones.add(btnGuardar);
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2;
        panel.add(botones, gbc);

        dlg.add(panel);
        dlg.setVisible(true);
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int y, String lbl, JComponent comp) {
        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 1; gbc.weightx = 0;
        p.add(UITheme.label(lbl), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        p.add(comp, gbc);
    }
}
