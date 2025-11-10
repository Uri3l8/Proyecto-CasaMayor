/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.service;

import com.casamayor.data.ConfiguracionCentroDAO;
import com.casamayor.model.ConfiguracionCentro;

/**
 * @author Capito
 * Servicio de Configuración del centro.
 * Proporciona acceso limpio entre el controlador y el DAO.
 */
public class ConfiguracionService {

    private final ConfiguracionCentroDAO configDAO;

    public ConfiguracionService() {
        this.configDAO = new ConfiguracionCentroDAO();
    }

    /** Obtiene los datos actuales del centro (id = 1). */
    public ConfiguracionCentro obtener() {
        return configDAO.obtener();
    }

    /**
     * Guarda los datos del centro.
     * Retorna true si se guardó correctamente, false si faltan campos.
     */
    public boolean guardar(String nombre, String direccion, String telefono) {
        // Normalización y validación mínima
        String n = (nombre == null) ? "" : nombre.trim();
        String d = (direccion == null) ? "" : direccion.trim();
        String t = (telefono == null) ? "" : telefono.trim();

        if (n.isEmpty() || d.isEmpty() || t.isEmpty()) {
            return false;
        }

        return configDAO.guardar(n, d, t);
    }
}


