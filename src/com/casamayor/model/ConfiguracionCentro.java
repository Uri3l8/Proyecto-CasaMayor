/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.model;

import java.time.LocalDateTime;
import java.util.Objects;

/** 
 * @author Gerson
 * Configuración general del centro (tabla: configuracion_centro). 
 */
public class ConfiguracionCentro {

    private Long id;                 // normalmente 1
    private String nombreCentro;
    private String direccionCentro;
    private String telefonoCentro;
    private LocalDateTime updatedAt; // <- NUEVO

    // Getters y Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombreCentro() { return nombreCentro; }
    public void setNombreCentro(String nombreCentro) { this.nombreCentro = nombreCentro; }

    public String getDireccionCentro() { return direccionCentro; }
    public void setDireccionCentro(String direccionCentro) { this.direccionCentro = direccionCentro; }

    public String getTelefonoCentro() { return telefonoCentro; }
    public void setTelefonoCentro(String telefonoCentro) { this.telefonoCentro = telefonoCentro; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Utilitarios
    @Override public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConfiguracionCentro)) return false;
        ConfiguracionCentro that = (ConfiguracionCentro) o;
        return Objects.equals(id, that.id);
    }
    @Override public int hashCode() { return Objects.hashCode(id); }

    @Override public String toString() {
        return "ConfiguracionCentro{" +
                "id=" + id +
                ", nombreCentro='" + nombreCentro + '\'' +
                ", direccionCentro='" + direccionCentro + '\'' +
                ", telefonoCentro='" + telefonoCentro + '\'' +
                ", updatedAt=" + updatedAt +
                '}';
    }
}

