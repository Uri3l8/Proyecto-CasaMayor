/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.model;

/**
 *
 * @author Capito
 */

import java.time.LocalDateTime;
import java.util.Objects;

/** Incidencia registrada para un residente. */
public class Incidencia {
    private Long id;
    private LocalDateTime fechaHora;
    private TipoIncidencia tipo;
    private SeveridadIncidencia severidad;
    private String descripcion;
    private Long residenteId;               // FK
    private EstadoIncidencia estado;
    private LocalDateTime creadoEn;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public TipoIncidencia getTipo() { return tipo; }
    public void setTipo(TipoIncidencia tipo) { this.tipo = tipo; }

    public SeveridadIncidencia getSeveridad() { return severidad; }
    public void setSeveridad(SeveridadIncidencia severidad) { this.severidad = severidad; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Long getResidenteId() { return residenteId; }
    public void setResidenteId(Long residenteId) { this.residenteId = residenteId; }

    public EstadoIncidencia getEstado() { return estado; }
    public void setEstado(EstadoIncidencia estado) { this.estado = estado; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

    @Override public boolean equals(Object o){ return o instanceof Incidencia && Objects.equals(id, ((Incidencia)o).id); }
    @Override public int hashCode(){ return Objects.hashCode(id); }
}
