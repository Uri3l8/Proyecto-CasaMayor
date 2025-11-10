/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
*/
package com.casamayor.data;

import com.casamayor.model.*;
import com.casamayor.util.Conectar;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

/** 
 * @author Capito
 * DAO para tabla `residente` (usa created_at, updated_at, deleted_at). 
 */
public class ResidenteDAO extends BaseDAO {

    private final Conectar conectar = new Conectar();
    private static final DateTimeFormatter FORMATO_DDMMYYYY = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public long crear(Residente r) throws SQLException {
        final String sql = """
            INSERT INTO residente
            (nombres, apellidos, fecha_nac, edad, sexo, habitacion, cama,
             alergias, diagnosticos, restricciones, contacto_familiar, telefono_familiar,
             estado, activo, created_at, updated_at, deleted_at)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, NOW(), NOW(), NULL)
        """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, r.getNombres());
            ps.setString(2, r.getApellidos());
            // --- conversión segura de fecha (usa tu método setLocalDate)
            LocalDate fechaSegura = convertirFecha(r.getFechaTexto(), r.getFechaNacimiento());
            setLocalDate(ps, 3, fechaSegura);
            ps.setInt(4, r.getEdad());
            ps.setString(5, r.getSexo() == null ? null : r.getSexo().name());
            ps.setString(6, r.getHabitacion());
            ps.setString(7, r.getCama());
            ps.setString(8, r.getAlergias());
            ps.setString(9, r.getDiagnosticos());
            ps.setString(10, r.getRestricciones());
            ps.setString(11, r.getContactoFamiliar());
            ps.setString(12, r.getTelefonoFamiliar());
            ps.setString(13, r.getEstado() == null ? EstadoResidente.ACTIVO.name() : r.getEstado().name());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getLong(1);
            }
        }
        throw new SQLException("No se generó ID del residente");
    }

    public void actualizar(Residente r) throws SQLException {
        final String sql = """
            UPDATE residente SET
              nombres=?, apellidos=?, fecha_nac=?, edad=?, sexo=?, habitacion=?, cama=?,
              alergias=?, diagnosticos=?, restricciones=?, contacto_familiar=?, telefono_familiar=?,
              estado=?, activo=?, updated_at=NOW()
            WHERE id=?
        """;
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, r.getNombres());
            ps.setString(2, r.getApellidos());
            LocalDate fechaSegura = convertirFecha(r.getFechaTexto(), r.getFechaNacimiento());
            setLocalDate(ps, 3, fechaSegura);
            ps.setInt(4, r.getEdad());
            ps.setString(5, r.getSexo() == null ? null : r.getSexo().name());
            ps.setString(6, r.getHabitacion());
            ps.setString(7, r.getCama());
            ps.setString(8, r.getAlergias());
            ps.setString(9, r.getDiagnosticos());
            ps.setString(10, r.getRestricciones());
            ps.setString(11, r.getContactoFamiliar());
            ps.setString(12, r.getTelefonoFamiliar());
            ps.setString(13, r.getEstado() == null ? EstadoResidente.ACTIVO.name() : r.getEstado().name());
            ps.setBoolean(14, r.isActivo());
            ps.setLong(15, r.getId());
            ps.executeUpdate();
        }
    }

    public void eliminar(long id) throws SQLException {
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(
                 "UPDATE residente SET activo=0, deleted_at=NOW(), updated_at=NOW() WHERE id=?")) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    public Residente obtener(long id) throws SQLException {
        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement("SELECT * FROM residente WHERE id=?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Residente> listar(String texto, String campo, boolean soloActivos) throws SQLException {
        String sql = "SELECT * FROM residente WHERE 1=1";
        List<Object> params = new ArrayList<>();

        String cmp = campo == null ? "Nombre" : campo.trim();

        if (texto != null && !texto.isBlank()) {
            switch (cmp.toLowerCase()) {
                case "apellido" ->
                    { sql += " AND apellidos LIKE ?";  params.add("%"+texto.trim()+"%"); }
                case "habitación", "habitacion" ->
                    { sql += " AND habitacion LIKE ?"; params.add("%"+texto.trim()+"%"); }
                case "estado" -> {
                    String e = texto.trim().toLowerCase();
                    String enumVal = e.startsWith("egr") ? "EGRESADO"
                                   : e.startsWith("fal") ? "FALLECIDO"
                                   : "ACTIVO";
                    sql += " AND estado = ?";
                    params.add(enumVal);
                }
                default ->
                    { sql += " AND nombres LIKE ?";    params.add("%"+texto.trim()+"%"); }
            }
        }
        if (soloActivos) sql += " AND activo=1";
        sql += " ORDER BY apellidos, nombres";

        try (Connection cn = conectar.getConexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            int i = 1;
            for (Object p : params) ps.setObject(i++, p);
            try (ResultSet rs = ps.executeQuery()) {
                List<Residente> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        }
    }

    /** Conversión segura: usa texto si existe, de lo contrario el LocalDate */
    private LocalDate convertirFecha(String texto, LocalDate original) {
        if (texto != null && !texto.trim().isEmpty()) {
            try {
                return LocalDate.parse(texto.trim(), FORMATO_DDMMYYYY);
            } catch (DateTimeParseException e) {
                System.err.println("Formato de fecha inválido: " + texto);
            }
        }
        return original;
    }

    private Residente map(ResultSet rs) throws SQLException {
        Residente r = new Residente();
        r.setId(rs.getLong("id"));
        r.setNombres(rs.getString("nombres"));
        r.setApellidos(rs.getString("apellidos"));
        r.setFechaNacimiento(getLocalDate(rs, "fecha_nac"));
        r.setEdad(rs.getInt("edad"));
        String sx = rs.getString("sexo");
        r.setSexo(sx == null ? null : Sexo.valueOf(sx));
        r.setHabitacion(rs.getString("habitacion"));
        r.setCama(rs.getString("cama"));
        r.setAlergias(rs.getString("alergias"));
        r.setDiagnosticos(rs.getString("diagnosticos"));
        r.setRestricciones(rs.getString("restricciones"));
        r.setContactoFamiliar(rs.getString("contacto_familiar"));
        r.setTelefonoFamiliar(rs.getString("telefono_familiar"));
        r.setEstado(EstadoResidente.valueOf(rs.getString("estado")));
        r.setActivo(rs.getBoolean("activo"));
        r.setCreadoEn(getLocalDateTime(rs, "created_at"));
        r.setActualizadoEn(getLocalDateTime(rs, "updated_at"));
        r.setEliminadoEn(getLocalDateTime(rs, "deleted_at"));
        return r;
    }
}
