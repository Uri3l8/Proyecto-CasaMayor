/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
// com/casamayor/model/Cuidado.java
package com.casamayor.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 
 * @author Capito
 */

public class Cuidado {
    private Long responsableId;
    private String responsableNombre;
    private boolean activo;
    private Long id;
    private LocalDateTime fechaHora;
    private TipoCuidado tipo;
    private String detalle;
    private String responsable;
    private Long residenteId;
    private LocalDateTime creadoEn;

    // Campos para UI/filtros
    private LocalDate desde;
    private LocalDate hasta;
    private String residenteNombre;

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDateTime getFechaHora() { return fechaHora; }
    public void setFechaHora(LocalDateTime fechaHora) { this.fechaHora = fechaHora; }

    public TipoCuidado getTipo() { return tipo; }
    public void setTipo(TipoCuidado tipo) { this.tipo = tipo; }

    public String getDetalle() { return detalle; }
    public void setDetalle(String detalle) { this.detalle = detalle; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public Long getResidenteId() { return residenteId; }
    public void setResidenteId(Long residenteId) { this.residenteId = residenteId; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

    public LocalDate getDesde() { return desde; }
    public void setDesde(LocalDate desde) { this.desde = desde; }

    public LocalDate getHasta() { return hasta; }
    public void setHasta(LocalDate hasta) { this.hasta = hasta; }

    public String getResidenteNombre() { return residenteNombre; }
    public void setResidenteNombre(String residenteNombre) { this.residenteNombre = residenteNombre; }
    public Long getResponsableId() {
        return responsableId;
    }
    public void setResponsableId(Long responsableId) {
        this.responsableId = responsableId;
    }
    public String getResponsableNombre() {
        return responsableNombre;
    }
    public void setResponsableNombre(String responsableNombre) {
        this.responsableNombre = responsableNombre;
}


    @Override public boolean equals(Object o){ return o instanceof Cuidado && Objects.equals(id, ((Cuidado)o).id); }
    @Override public int hashCode(){ return Objects.hashCode(id); }
}
