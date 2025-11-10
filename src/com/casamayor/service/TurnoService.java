/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.service;

import com.casamayor.data.TurnoDAO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Gerson 
 * Servicio de Turnos.
 */
public class TurnoService {

    private final TurnoDAO turnoDAO = new TurnoDAO();

    // ID por defecto si no se conoce el empleado (trazabilidad mínima)
    private static final Long DEFAULT_EMPLEADO_ID = 1L;

    /** Resuelve empleado: prioriza el id explícito; si es null, intenta por nombre; si falla, usa DEFAULT. */
    private Long resolveEmpleadoId(Long empleadoId, String encargadoNombre) {
        if (empleadoId != null) return empleadoId;
        Long byName = turnoDAO.findEmpleadoIdByNombre(encargadoNombre);
        return (byName != null) ? byName : DEFAULT_EMPLEADO_ID;
    }

    private String normNombre(String nombre) {
        if (nombre == null) return null;
        String n = nombre.trim();
        return n.isEmpty() ? null : n;
    }

    //  Listado / Conteo

    public List<Object[]> listar(String tipo, LocalDate desde, LocalDate hasta, int offset, int limit) {
        return turnoDAO.listar(
                normTipo(tipo),
                desde,
                ajustarHasta(desde, hasta),
                Math.max(0, offset),
                Math.max(1, limit)
        );
    }

    public int contar(String tipo, LocalDate desde, LocalDate hasta) {
        return turnoDAO.contar(
                normTipo(tipo),
                desde,
                ajustarHasta(desde, hasta)
        );
    }

    // CRUD con LocalDate

    public boolean crear(String tipo, LocalDate desde, LocalDate hasta, Long empleadoId, String encargadoNombre) {
        if (!validarBasico(tipo, desde, hasta)) return false;
        return turnoDAO.crear(
                normTipo(tipo),
                desde,
                ajustarHasta(desde, hasta),
                resolveEmpleadoId(empleadoId, encargadoNombre),
                normNombre(encargadoNombre)
        );
    }

    public boolean actualizar(Long id, String tipo, LocalDate desde, LocalDate hasta, Long empleadoId, String encargadoNombre) {
        if (id == null || !validarBasico(tipo, desde, hasta)) return false;
        return turnoDAO.actualizar(
                id,
                normTipo(tipo),
                desde,
                ajustarHasta(desde, hasta),
                resolveEmpleadoId(empleadoId, encargadoNombre),
                normNombre(encargadoNombre)
        );
    }

    public boolean eliminar(Long id) {
        if (id == null) return false;
        return turnoDAO.eliminar(id);
    }

    // CRUD con LocalDateTime

    public boolean crear(LocalDateTime inicio, LocalDateTime fin,
                         String tipo, Long empleadoId, String encargadoNombre, String estado) {
        if (!validarFechas(inicio, fin)) return false;
        return turnoDAO.crear(
                inicio, fin,
                normTipo(tipo),
                resolveEmpleadoId(empleadoId, encargadoNombre),
                normNombre(encargadoNombre),
                normEstado(estado)
        );
    }

    public boolean actualizar(Long id, LocalDateTime inicio, LocalDateTime fin,
                              String tipo, Long empleadoId, String encargadoNombre, String estado) {
        if (id == null || !validarFechas(inicio, fin)) return false;
        return turnoDAO.actualizar(
                id, inicio, fin,
                normTipo(tipo),
                resolveEmpleadoId(empleadoId, encargadoNombre),
                normNombre(encargadoNombre),
                normEstado(estado)
        );
    }

    // Utilidades

    private boolean validarBasico(String tipo, LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null) return false;
        if (hasta.isBefore(desde)) return false;
        String t = normTipo(tipo);
        return t != null && !t.isEmpty();
    }

    private boolean validarFechas(LocalDateTime inicio, LocalDateTime fin) {
        return inicio != null && fin != null && !fin.isBefore(inicio);
    }

    private LocalDate ajustarHasta(LocalDate desde, LocalDate hasta) {
        if (desde != null && hasta != null && hasta.isBefore(desde)) return desde;
        return hasta;
    }

    private String normTipo(String tipo) {
        if (tipo == null) return null;
        String t = tipo.trim().toLowerCase();
        if (t.startsWith("ma")) return "Mañana";
        if (t.startsWith("ta")) return "Tarde";
        if (t.startsWith("no")) return "Noche";
        if (t.startsWith("ex")) return "Extra";
        return tipo.trim();
    }

    private String normEstado(String estado) {
        if (estado == null) return "Programado";
        String e = estado.trim().toLowerCase();
        if (e.startsWith("prog")) return "Programado";
        if (e.startsWith("act"))  return "Activo";
        if (e.startsWith("cer"))  return "Cerrado";
        return estado.trim();
    }
}

