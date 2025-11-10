/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.data;

import com.casamayor.util.Conectar;

import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Gerson
 * DAO de Reportes. Columnas listar(): {ID, Categoría, Fecha, Descripción, Responsable}.
 */
public class ReporteDAO extends BaseDAO {

    private final Conectar conectar = new Conectar();

    // Modelo de filtros tipado 
    public static class FiltrosReporte {
        public final String categoria;       // igualdad
        public final LocalDate desde;        // fecha >=
        public final LocalDate hasta;        // fecha <=
        public final String responsableLike; // LIKE

        public FiltrosReporte(String categoria, LocalDate desde, LocalDate hasta, String responsableLike) {
            this.categoria = norm(categoria);
            this.desde = desde;
            this.hasta = hasta;
            this.responsableLike = norm(responsableLike);
        }
    }

    // Util 
    private static String norm(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    // COUNT con filtros
    public int contar(String categoria, LocalDate desde, LocalDate hasta, String responsableLike) {
        final String sql = """
            SELECT COUNT(1)
            FROM reporte r
            WHERE r.deleted_at IS NULL
              AND (? IS NULL OR r.categoria = ?)
              AND (? IS NULL OR r.fecha >= ?)
              AND (? IS NULL OR r.fecha <= ?)
              AND (? IS NULL OR r.responsable LIKE CONCAT('%', ?, '%'))
            """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int i = 1;
            ps.setString(i++, categoria); ps.setString(i++, categoria);
            if (desde == null) { ps.setObject(i++, null); ps.setObject(i++, null); }
            else { ps.setDate(i++, Date.valueOf(desde)); ps.setDate(i++, Date.valueOf(desde)); }
            if (hasta == null) { ps.setObject(i++, null); ps.setObject(i++, null); }
            else { ps.setDate(i++, Date.valueOf(hasta)); ps.setDate(i++, Date.valueOf(hasta)); }
            ps.setString(i++, responsableLike); ps.setString(i, responsableLike);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException ex) {
            throw new RuntimeException("SQL ReporteDAO.contar: " + ex.getMessage(), ex);
        }
    }

    // Mantener firma genérica y delegar
    public int contar(String tipo, Object filtros) {
        FiltrosReporte f = (filtros instanceof FiltrosReporte) ? (FiltrosReporte) filtros : new FiltrosReporte(null, null, null, null);
        return contar(f.categoria, f.desde, f.hasta, f.responsableLike);
    }

    // LISTAR con filtros + paginación
    public List<Object[]> listar(String categoria, LocalDate desde, LocalDate hasta, String responsableLike,
                                 int offset, int limit) {
        final String sql = """
            SELECT r.id,
                   r.categoria,
                   DATE_FORMAT(r.fecha, '%Y-%m-%d') AS fecha,
                   r.descripcion,
                   COALESCE(NULLIF(r.responsable, ''), 'Sin responsable') AS responsable
            FROM reporte r
            WHERE r.deleted_at IS NULL
              AND (? IS NULL OR r.categoria = ?)
              AND (? IS NULL OR r.fecha >= ?)
              AND (? IS NULL OR r.fecha <= ?)
              AND (? IS NULL OR r.responsable LIKE CONCAT('%', ?, '%'))
            ORDER BY r.fecha DESC, r.id DESC
            LIMIT ? OFFSET ?
            """;

        List<Object[]> out = new ArrayList<>();
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int i = 1;
            ps.setString(i++, categoria); ps.setString(i++, categoria);
            if (desde == null) { ps.setObject(i++, null); ps.setObject(i++, null); }
            else { ps.setDate(i++, Date.valueOf(desde)); ps.setDate(i++, Date.valueOf(desde)); }
            if (hasta == null) { ps.setObject(i++, null); ps.setObject(i++, null); }
            else { ps.setDate(i++, Date.valueOf(hasta)); ps.setDate(i++, Date.valueOf(hasta)); }
            ps.setString(i++, responsableLike); ps.setString(i++, responsableLike);
            ps.setInt(i++, Math.max(1, limit));
            ps.setInt(i,   Math.max(0, offset));

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Long id          = rs.getLong("id");
                    String cat       = rs.getString("categoria");
                    String fecha     = rs.getString("fecha");
                    String desc      = rs.getString("descripcion");
                    String resp      = rs.getString("responsable");
                    out.add(new Object[]{id, cat, fecha, desc, resp});
                }
            }
        } catch (SQLException ex) {
            throw new RuntimeException("SQL ReporteDAO.listar: " + ex.getMessage(), ex);
        }
        return out;
    }

    // Mantener firma genérica y delegar
    public List<Object[]> listar(String tipo, Object filtros, int offset, int limit) {
        FiltrosReporte f = (filtros instanceof FiltrosReporte) ? (FiltrosReporte) filtros : new FiltrosReporte(null, null, null, null);
        return listar(f.categoria, f.desde, f.hasta, f.responsableLike, offset, limit);
    }

    // CRUD básico
    public boolean crear(String categoria, LocalDate fecha, String descripcion, String responsable) {
        final String sql = """
            INSERT INTO reporte (categoria, fecha, descripcion, responsable, created_at, updated_at)
            VALUES (?, ?, ?, ?, NOW(), NOW())
            """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int i = 1;
            ps.setString(i++, norm(categoria));
            ps.setDate(i++, (fecha == null ? Date.valueOf(LocalDate.now()) : Date.valueOf(fecha)));
            if (descripcion == null || descripcion.trim().isEmpty()) ps.setNull(i++, Types.LONGVARCHAR);
            else ps.setString(i++, descripcion.trim());
            if (responsable == null || responsable.trim().isEmpty()) ps.setNull(i++, Types.VARCHAR);
            else ps.setString(i++, responsable.trim());

            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("SQL ReporteDAO.crear: " + ex.getMessage(), ex);
        }
    }

    public boolean actualizar(Long id, String categoria, LocalDate fecha, String descripcion, String responsable) {
        final String sql = """
            UPDATE reporte
               SET categoria = ?,
                   fecha = ?,
                   descripcion = ?,
                   responsable = ?,
                   updated_at = NOW()
             WHERE id = ? AND deleted_at IS NULL
            """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            int i = 1;
            ps.setString(i++, norm(categoria));
            ps.setDate(i++, (fecha == null ? Date.valueOf(LocalDate.now()) : Date.valueOf(fecha)));
            if (descripcion == null || descripcion.trim().isEmpty()) ps.setNull(i++, Types.LONGVARCHAR);
            else ps.setString(i++, descripcion.trim());
            if (responsable == null || responsable.trim().isEmpty()) ps.setNull(i++, Types.VARCHAR);
            else ps.setString(i++, responsable.trim());
            ps.setLong(i, id);

            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("SQL ReporteDAO.actualizar: " + ex.getMessage(), ex);
        }
    }

    public boolean eliminar(Long id) {
        final String sql = "UPDATE reporte SET deleted_at = NOW() WHERE id = ?";
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            throw new RuntimeException("SQL ReporteDAO.eliminar: " + ex.getMessage(), ex);
        }
    }

    // Sugerencias para responsable desde Turno
    public List<String> listarResponsablesSugeridosDesdeTurnos() {
        final String sql = """
            SELECT DISTINCT TRIM(t.encargado_nombre) AS nombre
            FROM turno t
            WHERE t.deleted_at IS NULL
              AND t.encargado_nombre IS NOT NULL
              AND t.encargado_nombre <> ''
            ORDER BY nombre
            """;
        List<String> out = new ArrayList<>();
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String n = rs.getString("nombre");
                if (n != null && !n.trim().isEmpty()) out.add(n);
            }
        } catch (SQLException ex) {
            throw new RuntimeException("SQL ReporteDAO.listarResponsablesSugeridosDesdeTurnos: " + ex.getMessage(), ex);
        }
        return out;
    }

    // Placeholders export (opcional)

    public void exportarExcel(String tipo, Object filtros, File destino) {
        throw new UnsupportedOperationException("Pendiente implementar exportarExcel");
    }

    public void exportarPdf(String tipo, Object filtros, File destino) {
        throw new UnsupportedOperationException("Pendiente implementar exportarPdf");
    }
}

