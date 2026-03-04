package com.sublimacion.dao;

import com.sublimacion.database.DatabaseConnection;
import com.sublimacion.model.DetallePedido;
import com.sublimacion.model.Pedido;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public List<Pedido> listarTodos() throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_Pedidos ORDER BY fecha_pedido DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapRowVista(rs));
        }
        return lista;
    }

    public List<Pedido> listarPorEstado(String estado) throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT * FROM vw_Pedidos WHERE estado = ? ORDER BY fecha_pedido DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRowVista(rs));
            }
        }
        return lista;
    }

    public List<Pedido> buscar(String texto) throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        String sql = """
            SELECT * FROM vw_Pedidos
            WHERE cliente_nombre LIKE ? OR CAST(id_pedido AS VARCHAR) = ?
            ORDER BY fecha_pedido DESC
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            ps.setString(2, texto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRowVista(rs));
            }
        }
        return lista;
    }

    public Pedido buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM vw_Pedidos WHERE id_pedido = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pedido p = mapRowVista(rs);
                    p.setDetalles(listarDetalles(id));
                    return p;
                }
            }
        }
        return null;
    }

    public int insertar(Pedido pedido) throws SQLException {
        String sql = """
            INSERT INTO Pedidos (id_cliente, fecha_entrega, estado, observaciones, total, adelanto)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        Connection conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, pedido.getIdCliente());
            if (pedido.getFechaEntrega() != null)
                ps.setTimestamp(2, Timestamp.valueOf(pedido.getFechaEntrega()));
            else ps.setNull(2, Types.TIMESTAMP);
            ps.setString(3, pedido.getEstado());
            ps.setString(4, pedido.getObservaciones());
            ps.setBigDecimal(5, pedido.getTotal());
            ps.setBigDecimal(6, pedido.getAdelanto());
            ps.executeUpdate();

            int idPedido = -1;
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) idPedido = keys.getInt(1);
            }

            if (idPedido > 0) {
                insertarDetalles(conn, idPedido, pedido.getDetalles());
            }
            conn.commit();
            return idPedido;
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public void actualizarEstado(int idPedido, String nuevoEstado) throws SQLException {
        String sql = "UPDATE Pedidos SET estado = ? WHERE id_pedido = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idPedido);
            ps.executeUpdate();
        }
    }

    public void actualizar(Pedido pedido) throws SQLException {
        String sql = """
            UPDATE Pedidos SET
                id_cliente = ?, fecha_entrega = ?, estado = ?,
                observaciones = ?, total = ?, adelanto = ?
            WHERE id_pedido = ?
            """;
        Connection conn = DatabaseConnection.getConnection();
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, pedido.getIdCliente());
            if (pedido.getFechaEntrega() != null)
                ps.setTimestamp(2, Timestamp.valueOf(pedido.getFechaEntrega()));
            else ps.setNull(2, Types.TIMESTAMP);
            ps.setString(3, pedido.getEstado());
            ps.setString(4, pedido.getObservaciones());
            ps.setBigDecimal(5, pedido.getTotal());
            ps.setBigDecimal(6, pedido.getAdelanto());
            ps.setInt(7, pedido.getIdPedido());
            ps.executeUpdate();

            // Reemplazar detalles
            eliminarDetalles(conn, pedido.getIdPedido());
            insertarDetalles(conn, pedido.getIdPedido(), pedido.getDetalles());

            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    private void insertarDetalles(Connection conn, int idPedido, List<DetallePedido> detalles)
            throws SQLException {
        String sql = """
            INSERT INTO DetallePedido (id_pedido, id_producto, cantidad, precio_unitario, personalizacion)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (DetallePedido d : detalles) {
                ps.setInt(1, idPedido);
                ps.setInt(2, d.getIdProducto());
                ps.setInt(3, d.getCantidad());
                ps.setBigDecimal(4, d.getPrecioUnitario());
                ps.setString(5, d.getPersonalizacion());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void eliminarDetalles(Connection conn, int idPedido) throws SQLException {
        String sql = "DELETE FROM DetallePedido WHERE id_pedido = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.executeUpdate();
        }
    }

    public List<DetallePedido> listarDetalles(int idPedido) throws SQLException {
        List<DetallePedido> lista = new ArrayList<>();
        String sql = """
            SELECT d.*, p.nombre AS producto_nombre
            FROM DetallePedido d
            INNER JOIN Productos p ON d.id_producto = p.id_producto
            WHERE d.id_pedido = ?
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetallePedido d = new DetallePedido();
                    d.setIdDetalle(rs.getInt("id_detalle"));
                    d.setIdPedido(idPedido);
                    d.setIdProducto(rs.getInt("id_producto"));
                    d.setProductoNombre(rs.getString("producto_nombre"));
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    d.setPersonalizacion(rs.getString("personalizacion"));
                    lista.add(d);
                }
            }
        }
        return lista;
    }

    public int contarPorEstado(String estado) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Pedidos WHERE estado = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    public double totalVentasMes() throws SQLException {
        String sql = """
            SELECT ISNULL(SUM(total), 0) FROM Pedidos
            WHERE estado != 'CANCELADO'
            AND MONTH(fecha_pedido) = MONTH(GETDATE())
            AND YEAR(fecha_pedido) = YEAR(GETDATE())
            """;
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getDouble(1);
        }
        return 0;
    }

    private Pedido mapRowVista(ResultSet rs) throws SQLException {
        Pedido p = new Pedido();
        p.setIdPedido(rs.getInt("id_pedido"));
        p.setIdCliente(rs.getInt("id_cliente"));
        p.setClienteNombre(rs.getString("cliente_nombre"));
        p.setClienteTelefono(rs.getString("telefono"));
        Timestamp fp = rs.getTimestamp("fecha_pedido");
        if (fp != null) p.setFechaPedido(fp.toLocalDateTime());
        Timestamp fe = rs.getTimestamp("fecha_entrega");
        if (fe != null) p.setFechaEntrega(fe.toLocalDateTime());
        p.setEstado(rs.getString("estado"));
        p.setTotal(rs.getBigDecimal("total"));
        p.setAdelanto(rs.getBigDecimal("adelanto"));
        p.setSaldo(rs.getBigDecimal("saldo"));
        p.setObservaciones(rs.getString("observaciones"));
        p.setNumItems(rs.getInt("num_items"));
        return p;
    }
}
