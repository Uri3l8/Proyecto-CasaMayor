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

// Entidad de dominio: Residente. 
public class Residente {
    private String fechaTexto;   
    private int edad;            
    private Long id;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private Sexo sexo;
    private String habitacion;
    private String cama;
    private String alergias;
    private String diagnosticos;
    private String restricciones;
    private String contactoFamiliar;
    private String telefonoFamiliar;
    private EstadoResidente estado;
    private boolean activo = true;
    private LocalDateTime creadoEn;
    private LocalDateTime eliminadoEn;
    private LocalDateTime actualizadoEn;

    public Residente() {}

    public Residente(Long id, String nombres, String apellidos, LocalDate fechaNacimiento,
                     Sexo sexo, String habitacion, String cama, String alergias,
                     String diagnosticos, String restricciones, String contactoFamiliar,
                     String telefonoFamiliar, EstadoResidente estado) {
        this.id = id;
        this.nombres = nombres;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.sexo = sexo;
        this.habitacion = habitacion;
        this.cama = cama;
        this.alergias = alergias;
        this.diagnosticos = diagnosticos;
        this.restricciones = restricciones;
        this.contactoFamiliar = contactoFamiliar;
        this.telefonoFamiliar = telefonoFamiliar;
        this.estado = estado;
    }
    public String getFechaTexto() {
    return fechaTexto;
    }

    public void setFechaTexto(String fechaTexto) {
        this.fechaTexto = fechaTexto;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getApellidos() { return apellidos; }
    public void setApellidos(String apellidos) { this.apellidos = apellidos; }

    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public void setFechaNacimiento(LocalDate fechaNacimiento) { this.fechaNacimiento = fechaNacimiento; }

    public Sexo getSexo() { return sexo; }
    public void setSexo(Sexo sexo) { this.sexo = sexo; }

    public String getHabitacion() { return habitacion; }
    public void setHabitacion(String habitacion) { this.habitacion = habitacion; }

    public String getCama() { return cama; }
    public void setCama(String cama) { this.cama = cama; }

    public String getAlergias() { return alergias; }
    public void setAlergias(String alergias) { this.alergias = alergias; }

    public String getDiagnosticos() { return diagnosticos; }
    public void setDiagnosticos(String diagnosticos) { this.diagnosticos = diagnosticos; }

    public String getRestricciones() { return restricciones; }
    public void setRestricciones(String restricciones) { this.restricciones = restricciones; }

    public String getContactoFamiliar() { return contactoFamiliar; }
    public void setContactoFamiliar(String contactoFamiliar) { this.contactoFamiliar = contactoFamiliar; }

    public String getTelefonoFamiliar() { return telefonoFamiliar; }
    public void setTelefonoFamiliar(String telefonoFamiliar) { this.telefonoFamiliar = telefonoFamiliar; }

    public EstadoResidente getEstado() { return estado; }
    public void setEstado(EstadoResidente estado) { this.estado = estado; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public LocalDateTime getCreadoEn() { return creadoEn; }
    public void setCreadoEn(LocalDateTime creadoEn) { this.creadoEn = creadoEn; }

    public LocalDateTime getActualizadoEn() { return actualizadoEn; }
    public void setActualizadoEn(LocalDateTime actualizadoEn) { this.actualizadoEn = actualizadoEn; }
    
    public LocalDateTime getEliminadoEn() { return eliminadoEn; }
    public void setEliminadoEn(LocalDateTime eliminadoEn) { this.eliminadoEn = eliminadoEn; }
    
   
    @Override
    public int hashCode() {
        return (id == null) ? 0 : id.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Residente r)) return false;
        return id != null && id.equals(r.id);
    }

    @Override
    public String toString() {
        return "Residente{id=" + id + ", nombres='" + nombres + "', apellidos='" + apellidos + "'}";
    }
}
