/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.data;

/**
 *
 * @author Gerson
 */

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** Clase base con utilidades comunes para todos los DAO. */
public abstract class BaseDAO {

    /** Cierra silenciosamente un recurso JDBC. */
    protected void close(AutoCloseable c) {
        if (c != null) {
            try { c.close(); } catch (Exception ignore) {}
        }
    }

    /** Convierte LocalDate a DATE SQL. */
    protected void setLocalDate(PreparedStatement ps, int idx, LocalDate value) throws SQLException {
        if (value == null) ps.setNull(idx, Types.DATE);
        else ps.setDate(idx, Date.valueOf(value));
    }

    /** Convierte LocalDateTime a TIMESTAMP SQL. */
    protected void setLocalDateTime(PreparedStatement ps, int idx, LocalDateTime value) throws SQLException {
        if (value == null) ps.setNull(idx, Types.TIMESTAMP);
        else ps.setTimestamp(idx, Timestamp.valueOf(value));
    }

    /** Recupera LocalDate desde ResultSet. */
    protected LocalDate getLocalDate(ResultSet rs, String col) throws SQLException {
        Date d = rs.getDate(col);
        return d == null ? null : d.toLocalDate();
    }

    /** Recupera LocalDateTime desde ResultSet. */
    protected LocalDateTime getLocalDateTime(ResultSet rs, String col) throws SQLException {
        Timestamp t = rs.getTimestamp(col);
        return t == null ? null : t.toLocalDateTime();
    }
}

