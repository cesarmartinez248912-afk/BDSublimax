package com.sublimacion.dao;

import com.sublimacion.database.DatabaseConnection;

import java.sql.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class CategoriaDAO {

    /** Devuelve mapa id → nombre de todas las categorías activas */
    public Map<Integer, String> listarTodas() throws SQLException {
        Map<Integer, String> map = new LinkedHashMap<>();
        String sql = "SELECT id_categoria, nombre FROM Categorias WHERE activo=1 ORDER BY nombre";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getInt(1), rs.getString(2));
        }
        return map;
    }
}
