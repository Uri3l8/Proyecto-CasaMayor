/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.data;

import com.casamayor.util.Conectar;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Capito
 * columnas por fila -> {id, "yyyy-MM-dd HH:mm", tipo, severidad, descripcion, residente, estado}
 */
public class IncidenciaDAO extends BaseDAO {

    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final Conectar conectar = new Conectar();

    // Listar con filtros y paginación
    public List<Object[]> listar(String severidad, String estado, LocalDate desde, LocalDate hasta, int offset, int limit) {
        final String sql = """
            SELECT i.id,
                   i.fecha_hora,
                   i.tipo,
                   i.severidad,
                   i.descripcion,
                   CONCAT(r.id, ' - ', COALESCE(r.nombres,''), ' ', COALESCE(r.apellidos,'')) AS residente,
                   i.estado
            FROM incidencia i
            LEFT JOIN residente r ON r.id = i.residente_id
            WHERE 1=1
              AND i.deleted_at IS NULL
              AND (? IS NULL OR i.severidad = ?)
              AND (? IS NULL OR i.estado   = ?)
              AND (? IS NULL OR DATE(i.fecha_hora) >= ?)
              AND (? IS NULL OR DATE(i.fecha_hora) <= ?)
            ORDER BY i.fecha_hora DESC
            LIMIT ? OFFSET ?
            """;

        List<Object[]> out = new ArrayList<>();
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int idx = 1;
            ps.setString(idx++, severidad); ps.setString(idx++, severidad);
            ps.setString(idx++, estado);    ps.setString(idx++, estado);

            if (desde == null) { ps.setObject(idx++, null); ps.setObject(idx++, null); }
            else { ps.setDate(idx++, Date.valueOf(desde)); ps.setDate(idx++, Date.valueOf(desde)); }

            if (hasta == null) { ps.setObject(idx++, null); ps.setObject(idx++, null); }
            else { ps.setDate(idx++, Date.valueOf(hasta)); ps.setDate(idx++, Date.valueOf(hasta)); }

            ps.setInt(idx++, Math.max(1, limit));
            ps.setInt(idx, Math.max(0, offset));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long id = rs.getLong(1);
                    Timestamp ts = rs.getTimestamp(2);
                    String fechaHoraStr = ts == null ? "" : ts.toLocalDateTime().format(DTF);
                    String tipo = rs.getString(3);
                    String sev  = rs.getString(4);
                    String desc = rs.getString(5);
                    String res  = rs.getString(6);
                    String est  = rs.getString(7);
                    out.add(new Object[]{id, fechaHoraStr, tipo, sev, desc, res, est});
                }
            }
        } catch (SQLException ex) {
            // log si aplica
        }
        return out;
    }

    // Contar con filtros
    public int contar(String severidad, String estado, LocalDate desde, LocalDate hasta) {
        final String sql = """
            SELECT COUNT(1)
            FROM incidencia i
            WHERE 1=1
              AND i.deleted_at IS NULL
              AND (? IS NULL OR i.severidad = ?)
              AND (? IS NULL OR i.estado   = ?)
              AND (? IS NULL OR DATE(i.fecha_hora) >= ?)
              AND (? IS NULL OR DATE(i.fecha_hora) <= ?)
            """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int idx = 1;
            ps.setString(idx++, severidad); ps.setString(idx++, severidad);
            ps.setString(idx++, estado);    ps.setString(idx++, estado);

            if (desde == null) { ps.setObject(idx++, null); ps.setObject(idx++, null); }
            else { ps.setDate(idx++, Date.valueOf(desde)); ps.setDate(idx++, Date.valueOf(desde)); }

            if (hasta == null) { ps.setObject(idx++, null); ps.setObject(idx++, null); }
            else { ps.setDate(idx++, Date.valueOf(hasta)); ps.setDate(idx++, Date.valueOf(hasta)); }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ex) {
            // log si aplica
        }
        return 0;
    }

    // Crear (usa residente_id; created_at/updated_at)
    public boolean crear(LocalDateTime fechaHora,
                         String tipo,
                         String severidad,
                         String descripcion,
                         String residente,   // formato esperado: "ID - Nombre Apellido" o solo "ID"
                         String estado) {
        final String sql = """
            INSERT INTO incidencia (fecha_hora, tipo, severidad, descripcion, residente_id, estado, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())
            """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(fechaHora));
            ps.setString(2, tipo);
            ps.setString(3, severidad);
            ps.setString(4, descripcion);
            ps.setLong(5, parseResidenteId(residente));
            ps.setString(6, estado);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            return false;
        }
    }

    // Actualizar (usa residente_id; updated_at)
    public boolean actualizar(Long id,
                              LocalDateTime fechaHora,
                              String tipo,
                              String severidad,
                              String descripcion,
                              String residente, // formato "ID - Nombre Apellido" o solo "ID"
                              String estado) {
        final String sql = """
            UPDATE incidencia
               SET fecha_hora  = ?,
                   tipo        = ?,
                   severidad   = ?,
                   descripcion = ?,
                   residente_id= ?,
                   estado      = ?,
                   updated_at  = NOW()
             WHERE id = ? AND deleted_at IS NULL
            """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setTimestamp(1, Timestamp.valueOf(fechaHora));
            ps.setString(2, tipo);
            ps.setString(3, severidad);
            ps.setString(4, descripcion);
            ps.setLong(5, parseResidenteId(residente));
            ps.setString(6, estado);
            ps.setLong(7, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            return false;
        }
    }

    // Borrado lógico
    public boolean eliminar(Long id) {
        final String sql = "UPDATE incidencia SET deleted_at = NOW() WHERE id = ?";
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            return false;
        }
    }

    // Compatibilidad con firmas antiguas (LocalDate). Delegan a las nuevas.
    public boolean crear(String severidad, String estado, LocalDate fecha, String descripcion) {
        if (fecha == null) return false;
        String tipo = "Otro";
        String residente = "";
        String desc = descripcion == null ? "" : descripcion.trim();
        return crear(fecha.atStartOfDay(), tipo, severidad, desc, residente, estado);
    }

    public boolean actualizar(Long id, String severidad, String estado, LocalDate fecha, String descripcion) {
        if (id == null || fecha == null) return false;
        String tipo = "Otro";
        String residente = "";
        String desc = descripcion == null ? "" : descripcion.trim();
        return actualizar(id, fecha.atStartOfDay(), tipo, severidad, desc, residente, estado);
    }

    // Extrae ID desde "123 - Nombre Apellido" o "123"
    private long parseResidenteId(String display) {
        if (display == null) return 0L;
        String s = display.trim();
        int dash = s.indexOf('-');
        String idPart = dash > 0 ? s.substring(0, dash).trim() : s;
        try { return Long.parseLong(idPart); } catch (NumberFormatException e) { return 0L; }
    }
}

