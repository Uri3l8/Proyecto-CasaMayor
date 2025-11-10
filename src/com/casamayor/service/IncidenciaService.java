/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.service;

import com.casamayor.data.IncidenciaDAO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Capito
 * Servicio de Incidencias.
 * Mantiene las firmas usadas por el controller: crear/actualizar con fechaHora, tipo, severidad, descripcion, residente, estado.
 */
public class IncidenciaService {

    private final IncidenciaDAO incidenciaDAO;

    public IncidenciaService() {
        this.incidenciaDAO = new IncidenciaDAO();
    }

    /**
     * Listado paginado. Debe devolver filas con columnas:
     * {id(Long), "yyyy-MM-dd HH:mm", tipo, severidad, descripcion, residente, estado}
     */
    public List<Object[]> listar(String severidad, String estado, LocalDate desde, LocalDate hasta, int offset, int limit) {
        return incidenciaDAO.listar(severidad, estado, desde, hasta, offset, limit);
    }

    /** Cuenta total según filtros. */
    public int contar(String severidad, String estado, LocalDate desde, LocalDate hasta) {
        return incidenciaDAO.contar(severidad, estado, desde, hasta);
    }

    public boolean crear(LocalDateTime fechaHora,
                         String tipo,
                         String severidad,
                         String descripcion,
                         String residente,
                         String estado) {
        if (fechaHora == null) return false;
        if (isBlank(tipo) || isBlank(severidad) || isBlank(residente) || isBlank(estado)) return false;
        String desc = descripcion == null ? "" : descripcion.trim();
        return incidenciaDAO.crear(fechaHora, tipo.trim(), severidad.trim(), desc, residente.trim(), estado.trim());
    }

    public boolean actualizar(Long id,
                              LocalDateTime fechaHora,
                              String tipo,
                              String severidad,
                              String descripcion,
                              String residente,
                              String estado) {
        if (id == null || fechaHora == null) return false;
        if (isBlank(tipo) || isBlank(severidad) || isBlank(residente) || isBlank(estado)) return false;
        String desc = descripcion == null ? "" : descripcion.trim();
        return incidenciaDAO.actualizar(id, fechaHora, tipo.trim(), severidad.trim(), desc, residente.trim(), estado.trim());
    }


    /** Compatibilidad: crea con LocalDate (usa 00:00). */
    public boolean crear(String severidad, String estado, LocalDate fecha, String descripcion) {
        if (fecha == null || isBlank(severidad) || isBlank(estado)) return false;
        // Valores por defecto para tipo y residente si se usa la firma antigua
        String tipo = "Otro";
        String residente = "";
        return crear(fecha.atStartOfDay(), tipo, severidad, descripcion, residente, estado);
    }

    /** Compatibilidad: actualiza con LocalDate (usa 00:00). */
    public boolean actualizar(Long id, String severidad, String estado, LocalDate fecha, String descripcion) {
        if (id == null || fecha == null || isBlank(severidad) || isBlank(estado)) return false;
        String tipo = "Otro";
        String residente = "";
        return actualizar(id, fecha.atStartOfDay(), tipo, severidad, descripcion, residente, estado);
    }


    public boolean eliminar(Long id) {
        if (id == null) return false;
        return incidenciaDAO.eliminar(id);
    }


    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }
}

