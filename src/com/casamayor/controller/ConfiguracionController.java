/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.controller;

import com.casamayor.service.ConfiguracionService;
import com.casamayor.ui.CasaMayorApp;

import javax.swing.*;

/**
 * @author Gerson
 * Controlador de Configuración general del centro.
 * Usa getters de la vista para acceder a los componentes.
 */
public class ConfiguracionController {

    private final CasaMayorApp view;
    private final ConfiguracionService configService;

    public ConfiguracionController(CasaMayorApp view) {
        this.view = view;
        this.configService = new ConfiguracionService();
    }

    /** Inicializa eventos y carga los datos actuales. */
    public void init() {
        view.getBtnGuardarConfig().addActionListener(e -> onGuardar());
        cargarConfiguracion();
    }

    /** Carga valores actuales en los campos del panel. */
    private void cargarConfiguracion() {
        var cfg = configService.obtener();
        if (cfg == null) {
            view.getTxtNombreCentro().setText("");
            view.getTxtTelefonoCentro().setText("");
            view.getTxtDireccionCentro().setText("");
            return;
        }
        // Comentario: usa getters del modelo según acordado
        view.getTxtNombreCentro().setText(nvl(cfg.getNombreCentro()));
        view.getTxtTelefonoCentro().setText(nvl(cfg.getTelefonoCentro()));
        view.getTxtDireccionCentro().setText(nvl(cfg.getDireccionCentro()));
    }

    /** Guarda la configuración. */
    private void onGuardar() {
        String nombre    = nvl(view.getTxtNombreCentro().getText()).trim();
        String telefono  = nvl(view.getTxtTelefonoCentro().getText()).trim();
        String direccion = nvl(view.getTxtDireccionCentro().getText()).trim();

        // Validación mínima
        if (nombre.isEmpty() || telefono.isEmpty() || direccion.isEmpty()) {
            JOptionPane.showMessageDialog(view, "Complete todos los campos antes de guardar.");
            return;
        }

        boolean ok = configService.guardar(nombre, direccion, telefono);
        if (ok) {
            JOptionPane.showMessageDialog(view, "Configuración guardada correctamente.");
            cargarConfiguracion(); // refrescar
        } else {
            JOptionPane.showMessageDialog(view, "Error al guardar la configuración.");
        }
    }

    // Utilidad local
    private static String nvl(String s) { return s == null ? "" : s; }
}
