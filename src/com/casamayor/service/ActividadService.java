/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.service;

import com.casamayor.data.ActividadDAO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Gerson
 * Servicio de Actividades.
 */
public class ActividadService {

    private final ActividadDAO actividadDAO;

    public ActividadService() {
        this.actividadDAO = new ActividadDAO();
    }

    //  Listado / Conteo

    public List<Object[]> listar(String categoria, LocalDate fecha, int offset, int limit) {
        return actividadDAO.listar(norm(categoria), fecha, offset, limit);
    }

    public int contar(String categoria, LocalDate fecha) {
        return actividadDAO.contar(norm(categoria), fecha);
    }

    //  Crear / Actualizar con responsable_nombre (nuevo flujo recomendado)

    public long crear(LocalDateTime fecha,
                      String categoria,
                      String actividad,
                      String lugar,
                      Long responsableId,
                      String responsableNombre,
                      Integer cupo,
                      Integer asistentes) {
        validarCrearActualizar(null, fecha, categoria);
        int cupoSafe = cupo == null ? 0 : cupo;
        int asisSafe = asistentes == null ? 0 : asistentes;
        return actividadDAO.crear(
                fecha,
                norm(categoria),
                nvl(actividad),
                nvl(lugar),
                responsableId,
                norm(responsableNombre),
                cupoSafe,
                asisSafe
        );
    }

    public void actualizar(Long id,
                           LocalDateTime fecha,
                           String categoria,
                           String actividad,
                           String lugar,
                           Long responsableId,
                           String responsableNombre,
                           Integer cupo,
                           Integer asistentes) {
        validarCrearActualizar(id, fecha, categoria);
        int cupoSafe = cupo == null ? 0 : cupo;
        int asisSafe = asistentes == null ? 0 : asistentes;
        actividadDAO.actualizar(
                id,
                fecha,
                norm(categoria),
                nvl(actividad),
                nvl(lugar),
                responsableId,
                norm(responsableNombre),
                cupoSafe,
                asisSafe
        );
    }

    //  Overloads legacy (compatibilidad): delegan al nuevo con responsableNombre=null

    public long crear(LocalDateTime fecha,
                      String categoria,
                      String actividad,
                      String lugar,
                      Long responsableId,
                      Integer cupo,
                      Integer asistentes) {
        return crear(fecha, categoria, actividad, lugar, responsableId, null, cupo, asistentes);
    }

    public void actualizar(Long id,
                           LocalDateTime fecha,
                           String categoria,
                           String actividad,
                           String lugar,
                           Long responsableId,
                           Integer cupo,
                           Integer asistentes) {
        actualizar(id, fecha, categoria, actividad, lugar, responsableId, null, cupo, asistentes);
    }

    //  Eliminar

    public boolean eliminar(Long id) {
        if (id == null) return false;
        return actividadDAO.eliminar(id);
    }

    //  Firmas antiguas no usadas

    public boolean crear(String categoria, LocalDate fecha, String descripcion) {
        throw new UnsupportedOperationException("Usar crear(LocalDateTime, String, String, String, Long, String, Integer, Integer)");
    }

    public boolean actualizar(Long id, String categoria, LocalDate fecha, String descripcion) {
        throw new UnsupportedOperationException("Usar actualizar(Long, LocalDateTime, String, String, String, Long, String, Integer, Integer)");
    }

    //  Helpers

    private static void validarCrearActualizar(Long id, LocalDateTime fecha, String categoria) {
        if (id != null && id <= 0) throw new IllegalArgumentException("id inválido");
        if (fecha == null) throw new IllegalArgumentException("fecha requerida");
        if (categoria == null || categoria.trim().isEmpty()) throw new IllegalArgumentException("categoria requerida");
    }

    private static String norm(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static String nvl(String s) {
        return s == null ? "" : s.trim();
    }
}
