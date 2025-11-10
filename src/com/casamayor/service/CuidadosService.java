/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.service;

/**
 *
 * @author Capito
 */

import com.casamayor.data.CuidadosDAO;
import com.casamayor.model.Cuidado;
import com.casamayor.model.TipoCuidado;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Lógica de aplicación para Cuidados. */
public class CuidadosService {

    private final CuidadosDAO dao = new CuidadosDAO();

    /** Crea un cuidado y devuelve el ID generado. */
    public long crear(Cuidado c) throws SQLException {
        validar(c);
        if (c.getFechaHora() == null) c.setFechaHora(LocalDateTime.now());
        return dao.crear(c);
    }

    /** Actualiza un cuidado existente. */
    public void actualizar(Cuidado c) throws SQLException {
        if (c.getId() == null) throw new IllegalArgumentException("ID requerido");
        validar(c);
        dao.actualizar(c);
    }

    /** Elimina un cuidado por ID. */
    public void eliminar(long id) throws SQLException {
        dao.eliminar(id);
    }

    /** Obtiene un cuidado por ID. */
    public Cuidado obtener(long id) throws SQLException {
        return dao.obtener(id);
    }

    /** Lista por filtros. */
    public List<Cuidado> listar(LocalDate desde, LocalDate hasta, TipoCuidado tipo, long residenteId) throws SQLException {
        return dao.listar(desde, hasta, tipo, residenteId);
    }

    /** Validación mínima. */
    private void validar(Cuidado c) {
        if (c == null) throw new IllegalArgumentException("Entidad requerida");
        if (c.getTipo() == null) throw new IllegalArgumentException("Tipo de cuidado requerido");
        if (c.getResidenteId() == null || c.getResidenteId() <= 0) throw new IllegalArgumentException("Residente requerido");
        // detalle/responsable opcionales
    }
}
