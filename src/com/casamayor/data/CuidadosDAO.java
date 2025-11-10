/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.data;

import com.casamayor.model.Cuidado;
import com.casamayor.model.TipoCuidado;
import com.casamayor.util.Conectar;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** DAO para la tabla `cuidado`. */
public class CuidadosDAO extends BaseDAO {

    private final Conectar conectar = new Conectar();

    /** Inserta y devuelve el ID generado. */
    public long crear(Cuidado c) throws SQLException {
        final String sql = """
            INSERT INTO cuidado
              (fecha_hora, tipo, detalle, responsable_id, residente_id, created_at, updated_at, deleted_at)
            VALUES
              (?, ?, ?, ?, ?, NOW(), NOW(), NULL)
        """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setLocalDateTime(ps, 1, c.getFechaHora());

            if (c.getTipo() == null) ps.setNull(2, Types.VARCHAR);
            else ps.setString(2, c.getTipo().name());

            if (c.getDetalle() == null) ps.setNull(3, Types.VARCHAR);
            else ps.setString(3, c.getDetalle());

            if (c.getResponsableId() == null) ps.setNull(4, Types.BIGINT);
            else ps.setLong(4, c.getResponsableId());

            ps.setLong(5, c.getResidenteId());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("No se generó ID del cuidado");
    }

    /** Actualiza por ID. */
    public void actualizar(Cuidado c) throws SQLException {
        final String sql = """
            UPDATE cuidado SET
              fecha_hora = ?, tipo = ?, detalle = ?, responsable_id = ?, residente_id = ?, updated_at = NOW()
            WHERE id = ? AND deleted_at IS NULL
        """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            setLocalDateTime(ps, 1, c.getFechaHora());

            if (c.getTipo() == null) ps.setNull(2, Types.VARCHAR);
            else ps.setString(2, c.getTipo().name());

            if (c.getDetalle() == null) ps.setNull(3, Types.VARCHAR);
            else ps.setString(3, c.getDetalle());

            if (c.getResponsableId() == null) ps.setNull(4, Types.BIGINT);
            else ps.setLong(4, c.getResponsableId());

            ps.setLong(5, c.getResidenteId());
            ps.setLong(6, c.getId());

            int rows = ps.executeUpdate();
            if (rows == 0) throw new SQLException("No se actualizó el registro (ID inexistente o eliminado).");
        }
    }

    /** Eliminación lógica. */
    public void eliminar(long id) throws SQLException {
        final String sql = "UPDATE cuidado SET deleted_at = NOW(), updated_at = NOW() WHERE id = ? AND deleted_at IS NULL";
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            int rows = ps.executeUpdate();
            if (rows == 0) throw new SQLException("No se eliminó el registro (ID inexistente o ya eliminado).");
        }
    }

    /** Obtiene por ID (solo no eliminados). */
    public Cuidado obtener(long id) throws SQLException {
        final String sql = "SELECT * FROM cuidado WHERE id = ? AND deleted_at IS NULL";
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    /**
     * Lista por filtros opcionales (solo no eliminados).
     * @param desde fecha inicial (incluyente)
     * @param hasta fecha final (incluyente)
     * @param tipo tipo de cuidado (null = cualquiera)
     * @param residenteId id de residente (<=0 = cualquiera)
     */
    public List<Cuidado> listar(LocalDate desde, LocalDate hasta, TipoCuidado tipo, long residenteId) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM cuidado WHERE deleted_at IS NULL");
        List<Object> params = new ArrayList<>();

        if (desde != null) {
            sql.append(" AND fecha_hora >= ?");
            params.add(Timestamp.valueOf(desde.atStartOfDay()));
        }
        if (hasta != null) {
            sql.append(" AND fecha_hora <= ?");
            params.add(Timestamp.valueOf(hasta.atTime(23, 59, 59)));
        }
        if (tipo != null) {
            sql.append(" AND tipo = ?");
            params.add(tipo.name());
        }
        if (residenteId > 0) {
            sql.append(" AND residente_id = ?");
            params.add(residenteId);
        }

        sql.append(" ORDER BY fecha_hora DESC, id DESC");

        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int i = 1;
            for (Object p : params) {
                if (p instanceof Timestamp ts) ps.setTimestamp(i++, ts);
                else if (p instanceof String s) ps.setString(i++, s);
                else if (p instanceof Long l) ps.setLong(i++, l);
                else ps.setObject(i++, p);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Cuidado> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    /** Mapea fila a entidad Cuidado. */
    private Cuidado map(ResultSet rs) throws SQLException {
        Cuidado c = new Cuidado();
        c.setId(rs.getLong("id"));
        c.setFechaHora(getLocalDateTime(rs, "fecha_hora"));
        String t = rs.getString("tipo");
        c.setTipo(t == null ? null : TipoCuidado.valueOf(t));
        c.setDetalle(rs.getString("detalle"));
        long rid = rs.getLong("residente_id");
        c.setResidenteId(rid);
        long respId = rs.getLong("responsable_id");
        if (!rs.wasNull()) c.setResponsableId(respId); else c.setResponsableId(null);
        c.setCreadoEn(getLocalDateTime(rs, "created_at"));
        return c;
    }
}

