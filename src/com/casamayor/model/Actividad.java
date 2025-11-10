/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.model;

/**
 *
 * @author Capito
 */
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/** Actividad programada del centro. */
public class Actividad {
    private Long id;
    private LocalDate fecha;
    private CategoriaActividad categoria;
    private String actividad;
    private String lugar;
    private String responsable;
    private Integer cupo;
    private Integer asistentes;
    private LocalDateTime creadoEn;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public CategoriaActividad getCategoria() { return categoria; }
    public void setCategoria(CategoriaActividad categoria) { this.categoria = categoria; }

    public String getActividad() { return actividad; }
    public void setActividad(String actividad) { this.actividad = actividad; }

    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public Integer getCupo() { return cupo; }
    public void setCupo(Integer cupo) { this.cupo = cupo; }

    public Integer getAsistentes() { return asistentes; }
    public void setAsistentes(Integer asistentes) { this.asistentes = asistentes; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

    @Override public boolean equals(Object o){ return o instanceof Actividad && Objects.equals(id, ((Actividad)o).id); }
    @Override public int hashCode(){ return Objects.hashCode(id); }
}
