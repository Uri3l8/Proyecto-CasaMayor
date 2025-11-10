/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.service;

/**
 *
 * @author Capito
 */
import com.casamayor.data.ResidenteDAO;
import com.casamayor.model.EstadoResidente;
import com.casamayor.model.Residente;
import java.sql.SQLException;
import java.util.List;

/** Lógica de aplicación para Residentes. */
public class ResidenteService {

    private final ResidenteDAO dao = new ResidenteDAO();

    /** Crea un residente y retorna el ID generado. */
    public long crear(Residente r) throws SQLException {
        validar(r);
        if (r.getEstado() == null) r.setEstado(EstadoResidente.ACTIVO);
        return dao.crear(r);
    }

    /** Actualiza un residente existente. */
    public void actualizar(Residente r) throws SQLException {
        if (null != r.getId()) {
        } else {
            throw new IllegalArgumentException("ID requerido");
        }
        validar(r);
        if (r.getEstado() == null) r.setEstado(EstadoResidente.ACTIVO);
        dao.actualizar(r);
    }

    /** Eliminación lógica. */
    public void eliminar(long id) throws SQLException {
        dao.eliminar(id);
    }

    /** Obtiene por ID. */
    public Residente obtener(long id) throws SQLException {
        return dao.obtener(id);
    }

    /** Listado con filtros básicos. */
    public List<Residente> listar(String texto, String campo, boolean soloActivos) throws SQLException {
        return dao.listar(texto, campo, soloActivos);
    }

    /** Validación mínima de negocio. */
    private void validar(Residente r) {
        if (r == null) throw new IllegalArgumentException("Entidad requerida");
        if (r.getNombres() == null || r.getNombres().isBlank())
            throw new IllegalArgumentException("Nombres requeridos");
        if (r.getApellidos() == null || r.getApellidos().isBlank())
            throw new IllegalArgumentException("Apellidos requeridos");
        // Campos opcionales: fechaNacimiento, sexo, habitacion, cama, etc.
    }
}
