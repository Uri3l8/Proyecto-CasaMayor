/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.data;

import com.casamayor.model.ConfiguracionCentro;
import com.casamayor.util.Conectar;

import java.sql.*;

/**
 * @author Capito
 * DAO de Configuración del centro.
 * Maneja una única fila (id = 1) en la tabla configuracion_centro.
 */
public class ConfiguracionCentroDAO extends BaseDAO {

    private final Conectar conectar = new Conectar();

    /** Obtiene el registro único de configuración (id=1). */
    public ConfiguracionCentro obtener() {
        final String sql = """
            SELECT id, nombre_centro, telefono, direccion, updated_at
            FROM configuracion_centro
            WHERE id = 1
        """;

        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                ConfiguracionCentro c = new ConfiguracionCentro();
                c.setId(rs.getLong("id"));
                c.setNombreCentro(rs.getString("nombre_centro"));
                c.setTelefonoCentro(rs.getString("telefono"));
                c.setDireccionCentro(rs.getString("direccion"));
                c.setUpdatedAt(rs.getTimestamp("updated_at") == null ? null
                        : rs.getTimestamp("updated_at").toLocalDateTime());
                return c;
            }
            return null;
        } catch (SQLException e) {
            throw new RuntimeException("Error al obtener configuración: " + e.getMessage(), e);
        }
    }

    /** Actualiza el registro de configuración principal (id=1). */
    public boolean guardar(String nombre, String direccion, String telefono) {
        final String sqlUpdate = """
            UPDATE configuracion_centro
               SET nombre_centro = ?, telefono = ?, direccion = ?, updated_at = NOW()
             WHERE id = 1
        """;

        final String sqlInsert = """
            INSERT INTO configuracion_centro (id, nombre_centro, telefono, direccion, updated_at)
            VALUES (1, ?, ?, ?, NOW())
        """;

        try (Connection cn = conectar.getConexion()) {
            try (PreparedStatement ps = cn.prepareStatement(sqlUpdate)) {
                ps.setString(1, nombre);
                ps.setString(2, telefono);
                ps.setString(3, direccion);
                int filas = ps.executeUpdate();
                if (filas > 0) return true;
            }

            try (PreparedStatement ps = cn.prepareStatement(sqlInsert)) {
                ps.setString(1, nombre);
                ps.setString(2, telefono);
                ps.setString(3, direccion);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error al guardar configuración: " + e.getMessage(), e);
        }
    }
}
