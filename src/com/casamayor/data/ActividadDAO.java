/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.data;

import com.casamayor.util.Conectar;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Gerson
 * DAO de Actividad (tabla: actividad).
 * Orden de columnas en listar(): {id, fecha(LocalDateTime), actividad, lugar, responsable_nombre, cupo, asistentes}.
 */
public class ActividadDAO extends BaseDAO {

    private final Conectar conectar = new Conectar();

    /** Lista con filtros (categoria, fecha) y paginación (offset, limit). */
    public List<Object[]> listar(String categoria, LocalDate fecha, int offset, int limit) {
        StringBuilder sql = new StringBuilder("""
            SELECT id, fecha, actividad, lugar,
                   COALESCE(NULLIF(responsable_nombre, ''), '') AS responsable_nombre,
                   cupo, asistentes
            FROM actividad
            WHERE deleted_at IS NULL
        """);

        List<Object> params = new ArrayList<>();
        if (categoria != null && !categoria.isBlank()) {
            sql.append(" AND categoria = ?");
            params.add(categoria.trim());
        }
        if (fecha != null) {
            sql.append(" AND fecha BETWEEN ? AND ?");
            params.add(Timestamp.valueOf(fecha.atStartOfDay()));
            params.add(Timestamp.valueOf(fecha.atTime(23, 59, 59)));
        }

        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;
        sql.append(" ORDER BY fecha DESC, id DESC LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {

            int i = 1;
            for (Object p : params) {
                if (p instanceof Timestamp ts)       ps.setTimestamp(i++, ts);
                else if (p instanceof Integer in)    ps.setInt(i++, in);
                else if (p instanceof Long l)        ps.setLong(i++, l);
                else if (p instanceof String s)      ps.setString(i++, s);
                else                                  ps.setObject(i++, p);
            }

            try (ResultSet rs = ps.executeQuery()) {
                List<Object[]> rows = new ArrayList<>();
                while (rs.next()) {
                    Object[] r = new Object[7];
                    r[0] = rs.getLong("id");
                    Timestamp fts = rs.getTimestamp("fecha");
                    r[1] = (fts == null ? null : fts.toLocalDateTime());
                    r[2] = rs.getString("actividad");
                    r[3] = rs.getString("lugar");
                    r[4] = rs.getString("responsable_nombre"); // texto para la UI
                    r[5] = rs.getInt("cupo");
                    r[6] = rs.getInt("asistentes");
                    rows.add(r);
                }
                return rows;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando actividades: " + e.getMessage(), e);
        }
    }

    /** Cuenta registros con los mismos filtros que listar. */
    public int contar(String categoria, LocalDate fecha) {
        StringBuilder sql = new StringBuilder("""
            SELECT COUNT(*) FROM actividad WHERE deleted_at IS NULL
        """);
        List<Object> params = new ArrayList<>();

        if (categoria != null && !categoria.isBlank()) {
            sql.append(" AND categoria = ?");
            params.add(categoria.trim());
        }
        if (fecha != null) {
            sql.append(" AND fecha BETWEEN ? AND ?");
            params.add(Timestamp.valueOf(fecha.atStartOfDay()));
            params.add(Timestamp.valueOf(fecha.atTime(23, 59, 59)));
        }

        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) {
                if (p instanceof Timestamp ts) ps.setTimestamp(i++, ts);
                else if (p instanceof String s) ps.setString(i++, s);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error contando actividades: " + e.getMessage(), e);
        }
    }

    /** Inserta y devuelve el ID generado (con responsable_nombre). */
    public long crear(LocalDateTime fecha,
                      String categoria,
                      String actividad,
                      String lugar,
                      Long responsableId,
                      String responsableNombre,
                      int cupo,
                      int asistentes) {
        final String sql = """
            INSERT INTO actividad
            (fecha, categoria, actividad, lugar, responsable_id, responsable_nombre, cupo, asistentes, created_at, updated_at, deleted_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW(), NOW(), NULL)
        """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setLocalDateTime(ps, 1, fecha);
            ps.setString(2, categoria);
            ps.setString(3, actividad);
            ps.setString(4, lugar);
            if (responsableId == null) ps.setNull(5, Types.BIGINT); else ps.setLong(5, responsableId);
            if (responsableNombre == null || responsableNombre.trim().isEmpty())
                ps.setNull(6, Types.VARCHAR);
            else
                ps.setString(6, responsableNombre.trim());
            ps.setInt(7, cupo);
            ps.setInt(8, asistentes);

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
            throw new SQLException("No se devolvió ID generado");
        } catch (SQLException e) {
            throw new RuntimeException("Error creando actividad: " + e.getMessage(), e);
        }
    }

    /** Overload legacy (compatibilidad): sin responsable_nombre. */
    public long crear(LocalDateTime fecha,
                      String categoria,
                      String actividad,
                      String lugar,
                      Long responsableId,
                      int cupo,
                      int asistentes) {
        return crear(fecha, categoria, actividad, lugar, responsableId, null, cupo, asistentes);
    }

    /** Actualiza por ID (incluye responsable_nombre). */
    public void actualizar(Long id,
                           LocalDateTime fecha,
                           String categoria,
                           String actividad,
                           String lugar,
                           Long responsableId,
                           String responsableNombre,
                           int cupo,
                           int asistentes) {
        final String sql = """
            UPDATE actividad SET
              fecha = ?, categoria = ?, actividad = ?, lugar = ?,
              responsable_id = ?, responsable_nombre = ?, cupo = ?, asistentes = ?, updated_at = NOW()
            WHERE id = ? AND deleted_at IS NULL
        """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            setLocalDateTime(ps, 1, fecha);
            ps.setString(2, categoria);
            ps.setString(3, actividad);
            ps.setString(4, lugar);
            if (responsableId == null) ps.setNull(5, Types.BIGINT); else ps.setLong(5, responsableId);
            if (responsableNombre == null || responsableNombre.trim().isEmpty())
                ps.setNull(6, Types.VARCHAR);
            else
                ps.setString(6, responsableNombre.trim());
            ps.setInt(7, cupo);
            ps.setInt(8, asistentes);
            ps.setLong(9, id);

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando actividad: " + e.getMessage(), e);
        }
    }

    /** Overload legacy (compatibilidad): sin responsable_nombre. */
    public void actualizar(Long id,
                           LocalDateTime fecha,
                           String categoria,
                           String actividad,
                           String lugar,
                           Long responsableId,
                           int cupo,
                           int asistentes) {
        actualizar(id, fecha, categoria, actividad, lugar, responsableId, null, cupo, asistentes);
    }

    /** Soft delete. */
    public boolean eliminar(Long id) {
        final String sql = "UPDATE actividad SET deleted_at = NOW(), updated_at = NOW() WHERE id = ? AND deleted_at IS NULL";
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando actividad: " + e.getMessage(), e);
        }
    }
}
