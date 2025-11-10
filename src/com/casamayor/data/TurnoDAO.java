/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.data;

import com.casamayor.util.Conectar;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Gerson 
 * DAO de Turno: { id, fecha, inicio, fin, tipo, encargado, estado }.
 */
public class TurnoDAO extends BaseDAO {

    private final Conectar conectar = new Conectar();

    public List<Object[]> listar(String tipo, LocalDate desde, LocalDate hasta, int offset, int limit) {
        final String sql = """
    SELECT t.id,
           DATE(t.inicio)                  AS fecha,
           TIME_FORMAT(t.inicio, '%H:%i')  AS hora_inicio,
           TIME_FORMAT(t.fin,    '%H:%i')  AS hora_fin,
           t.tipo,
           COALESCE(NULLIF(t.encargado_nombre, ''), 'Sin asignar') AS encargado,
           t.estado
    FROM turno t
    WHERE t.deleted_at IS NULL
      AND (? IS NULL OR t.tipo = ?)
      AND (? IS NULL OR DATE(t.inicio) >= ?)
      AND (? IS NULL OR DATE(t.inicio) <= ?)
    ORDER BY t.inicio DESC
    LIMIT ? OFFSET ?
    """;
        List<Object[]> out = new ArrayList<>();
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int i = 1;
            ps.setString(i++, tipo); ps.setString(i++, tipo);
            if (desde == null) { ps.setObject(i++, null); ps.setObject(i++, null); }
            else { ps.setDate(i++, Date.valueOf(desde)); ps.setDate(i++, Date.valueOf(desde)); }
            if (hasta == null) { ps.setObject(i++, null); ps.setObject(i++, null); }
            else { ps.setDate(i++, Date.valueOf(hasta)); ps.setDate(i++, Date.valueOf(hasta)); }
            ps.setInt(i++, Math.max(1, limit));
            ps.setInt(i,   Math.max(0, offset));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long id = rs.getLong("id");
                    String fecha = rs.getString("fecha");
                    String inicio = rs.getString("hora_inicio");
                    String fin = rs.getString("hora_fin");
                    String tpo = rs.getString("tipo");
                    String enc = rs.getString("encargado");
                    String est = rs.getString("estado");
                    out.add(new Object[]{id, fecha, inicio, fin, tpo, enc, est});
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("SQL TurnoDAO.listar: " + ex.getMessage(), ex);
        }
        return out;
    }

    public int contar(String tipo, LocalDate desde, LocalDate hasta) {
        final String sql = """
            SELECT COUNT(1)
            FROM turno t
            WHERE t.deleted_at IS NULL
              AND (? IS NULL OR t.tipo = ?)
              AND (? IS NULL OR DATE(t.inicio) >= ?)
              AND (? IS NULL OR DATE(t.inicio) <= ?)
            """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int i = 1;
            ps.setString(i++, tipo); ps.setString(i++, tipo);
            if (desde == null) { ps.setObject(i++, null); ps.setObject(i++, null); }
            else { ps.setDate(i++, Date.valueOf(desde)); ps.setDate(i++, Date.valueOf(desde)); }
            if (hasta == null) { ps.setObject(i++, null); ps.setObject(i++, null); }
            else { ps.setDate(i++, Date.valueOf(hasta)); ps.setDate(i++, Date.valueOf(hasta)); }

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("SQL TurnoDAO.contar: " + ex.getMessage(), ex);
        }
    }

    /** Busca el ID de empleado por nombre exacto (case-insensitive). Retorna null si no hay coincidencia. */
    public Long findEmpleadoIdByNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) return null;
        final String sql = "SELECT id FROM empleado WHERE LOWER(TRIM(nombre)) = LOWER(TRIM(?)) LIMIT 1";
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong(1);
                return null;
            }
        } catch (SQLException ex) {
            // No elevamos excepción: simplemente devolvemos null y que el servicio aplique el DEFAULT
            return null;
        }
    }

    public boolean crear(LocalDateTime inicio,
                         LocalDateTime fin,
                         String tipo,
                         Long empleadoId,
                         String encargadoNombre,
                         String estado) {
        final String sql = """
            INSERT INTO turno (tipo, inicio, fin, empleado_id, encargado_nombre, estado, created_at, updated_at)
            VALUES (?, ?, ?, ?, ?, ?, NOW(), NOW())
            """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int i = 1;
            ps.setString(i++, tipo);
            ps.setTimestamp(i++, Timestamp.valueOf(inicio));
            ps.setTimestamp(i++, Timestamp.valueOf(fin));
            if (empleadoId == null) ps.setNull(i++, Types.BIGINT); else ps.setLong(i++, empleadoId);
            if (encargadoNombre == null || encargadoNombre.isBlank()) ps.setNull(i++, Types.VARCHAR);
            else ps.setString(i++, encargadoNombre.trim());
            ps.setString(i++, estado);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("SQL TurnoDAO.crear: " + ex.getMessage(), ex);
        }
    }

    public boolean actualizar(Long id,
                              LocalDateTime inicio,
                              LocalDateTime fin,
                              String tipo,
                              Long empleadoId,
                              String encargadoNombre,
                              String estado) {
        final String sql = """
            UPDATE turno
               SET tipo = ?,
                   inicio = ?,
                   fin = ?,
                   empleado_id = ?,
                   encargado_nombre = ?,
                   estado = ?,
                   updated_at = NOW()
             WHERE id = ? AND deleted_at IS NULL
            """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int i = 1;
            ps.setString(i++, tipo);
            ps.setTimestamp(i++, Timestamp.valueOf(inicio));
            ps.setTimestamp(i++, Timestamp.valueOf(fin));
            if (empleadoId == null) ps.setNull(i++, Types.BIGINT); else ps.setLong(i++, empleadoId);
            if (encargadoNombre == null || encargadoNombre.isBlank()) ps.setNull(i++, Types.VARCHAR);
            else ps.setString(i++, encargadoNombre.trim());
            ps.setString(i++, estado);
            ps.setLong(i++, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("SQL TurnoDAO.actualizar: " + ex.getMessage(), ex);
        }
    }

    public boolean crear(LocalDateTime inicio,
                         LocalDateTime fin,
                         String tipo,
                         Long empleadoId,
                         String estado) {
        return crear(inicio, fin, tipo, empleadoId, null, estado);
    }

    public boolean actualizar(Long id,
                              LocalDateTime inicio,
                              LocalDateTime fin,
                              String tipo,
                              Long empleadoId,
                              String estado) {
        return actualizar(id, inicio, fin, tipo, empleadoId, null, estado);
    }

    public boolean eliminar(Long id) {
        final String sql = "UPDATE turno SET deleted_at = NOW() WHERE id = ?";
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("SQL TurnoDAO.eliminar: " + ex.getMessage(), ex);
        }
    }

    public boolean crear(String tipo, LocalDate desde, LocalDate hasta, Long empleadoId, String encargadoNombre) {
        if (desde == null || hasta == null) return false;
        LocalTime[] r = rangoPorTipo(tipo);
        return crear(LocalDateTime.of(desde, r[0]),
                     LocalDateTime.of(hasta, r[1]),
                     tipo, empleadoId, encargadoNombre, "Programado");
    }

    public boolean crear(String tipo, LocalDate desde, LocalDate hasta, Long empleadoId) {
        return crear(tipo, desde, hasta, empleadoId, null);
    }

    public boolean actualizar(Long id, String tipo, LocalDate desde, LocalDate hasta, Long empleadoId, String encargadoNombre) {
        if (id == null || desde == null || hasta == null) return false;
        LocalTime[] r = rangoPorTipo(tipo);
        return actualizar(id,
                LocalDateTime.of(desde, r[0]),
                LocalDateTime.of(hasta, r[1]),
                tipo, empleadoId, encargadoNombre, "Programado");
    }

    public boolean actualizar(Long id, String tipo, LocalDate desde, LocalDate hasta, Long empleadoId) {
        return actualizar(id, tipo, desde, hasta, empleadoId, null);
    }

    private LocalTime[] rangoPorTipo(String tipo) {
        if (tipo == null) tipo = "";
        switch (tipo.trim().toLowerCase()) {
            case "mañana": return new LocalTime[]{LocalTime.of(6, 0),  LocalTime.of(14, 0)};
            case "tarde":  return new LocalTime[]{LocalTime.of(14, 0), LocalTime.of(22, 0)};
            case "noche":  return new LocalTime[]{LocalTime.of(22, 0), LocalTime.of(6, 0)};
            default:       return new LocalTime[]{LocalTime.of(8, 0),  LocalTime.of(12, 0)};
        }
    }
}

