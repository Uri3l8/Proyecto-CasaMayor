/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.service;

import com.casamayor.data.ReporteDAO;

import java.io.File;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * @author Gerson
 * Servicio de Reportes.
 * Normaliza entradas, aplica defaults mínimos y delega en ReporteDAO.
 */
public class ReporteService {

    private final ReporteDAO reporteDAO = new ReporteDAO();

    //  Normalización básica 
    private static String norm(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    // Filtros tipados para uso en controller 
    public static class Filtros {
        public final String categoria;        // igualdad
        public final LocalDate desde;         // fecha >=
        public final LocalDate hasta;         // fecha <=
        public final String responsableLike;  // LIKE
        public Filtros(String categoria, LocalDate desde, LocalDate hasta, String responsableLike) {
            this.categoria = norm(categoria);
            this.desde = desde;
            this.hasta = hasta;
            this.responsableLike = norm(responsableLike);
        }
    }

    // LISTAR / CONTAR
    /**
     * Listado paginado en el orden esperado por la UI:
     * {ID, Categoría, Fecha(yyyy-MM-dd), Descripción, Responsable}.
     */
    public List<Object[]> listar(Filtros f, int offset, int limit) {
        if (limit <= 0) limit = 20;
        if (offset < 0) offset = 0;
        return reporteDAO.listar(
                f == null ? null : f.categoria,
                f == null ? null : f.desde,
                f == null ? null : f.hasta,
                f == null ? null : f.responsableLike,
                offset, limit
        );
    }

    /**
     * Contar con los mismos filtros que listar().
     */
    public int contar(Filtros f) {
        return reporteDAO.contar(
                f == null ? null : f.categoria,
                f == null ? null : f.desde,
                f == null ? null : f.hasta,
                f == null ? null : f.responsableLike
        );
    }

    // Firmas genéricas para compatibilidad con tu patrón existente
    public int contar(String tipo, Object filtros) {
        return reporteDAO.contar(tipo, filtros);
    }

    public List<Object[]> listar(String tipo, Object filtros, int offset, int limit) {
        return reporteDAO.listar(tipo, filtros, offset, limit);
    }
    // CRUD
    /**
     * Crear reporte. Fecha por defecto: hoy si viene null.
     */
    public boolean crear(String categoria, LocalDate fecha, String descripcion, String responsable) {
        return reporteDAO.crear(
                norm(categoria),
                (fecha == null ? LocalDate.now() : fecha),
                norm(descripcion),
                norm(responsable)
        );
    }

    /**
     * Actualizar reporte por id.
     */
    public boolean actualizar(Long id, String categoria, LocalDate fecha, String descripcion, String responsable) {
        if (id == null) return false;
        return reporteDAO.actualizar(
                id,
                norm(categoria),
                (fecha == null ? LocalDate.now() : fecha),
                norm(descripcion),
                norm(responsable)
        );
    }

    /**
     * Soft delete.
     */
    public boolean eliminar(Long id) {
        if (id == null) return false;
        return reporteDAO.eliminar(id);
    }

    // Exportaciones (placeholders alineados)

    public void exportarExcel(String tipo, Object filtros, File destino) {
        if (tipo == null || tipo.trim().isEmpty() || destino == null) return;
        reporteDAO.exportarExcel(tipo.trim(), filtros, destino);
    }

    public void exportarPdf(String tipo, Object filtros, File destino) {
        if (tipo == null || tipo.trim().isEmpty() || destino == null) return;
        reporteDAO.exportarPdf(tipo.trim(), filtros, destino);
    }

    // Catálogo de responsables desde Turnos

    /**
     * Lista de responsables sugeridos a partir de turno.encargado_nombre.
     * Para poblar el combo editable del diálogo.
     */
    public List<String> listarResponsablesSugeridos() {
        List<String> l = reporteDAO.listarResponsablesSugeridosDesdeTurnos();
        return (l == null) ? Collections.emptyList() : l;
    }
}

