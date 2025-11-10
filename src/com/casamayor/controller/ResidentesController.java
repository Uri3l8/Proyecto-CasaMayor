/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.controller;
import com.casamayor.model.EstadoResidente;
import com.casamayor.model.Residente;
import com.casamayor.model.Sexo;
import com.casamayor.service.ResidenteService;
import com.casamayor.ui.CasaMayorApp;
import com.casamayor.ui.table.ResidenteTableModel;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * @author Gerson
 * Controlador de la pestaña Residentes.
 * Usa el DefaultTableModel del formulario.
 */
public class ResidentesController  {

    private final CasaMayorApp view;
    private final ResidenteService service = new ResidenteService();
    private final ResidenteTableModel tableModel = new ResidenteTableModel();
    private final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private Long editId = null;
    private int page = 1;
    private final int pageSize = 20;

    public ResidentesController(CasaMayorApp view) {
        this.view = view;
    }

    public void init() {
        view.getTblResidentes().setModel(tableModel);

        view.getTblResidentes().getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                int row = view.getTblResidentes().getSelectedRow();
                if (row >= 0) {
                    Residente r = tableModel.getAt(row);
                    llenarFormulario(r);
                    editId = r.getId();
                }
            }
        });

        view.getBtnBuscar().addActionListener(e -> {
            page = 1;
            view.getSpPagina().setValue(page);
            cargarTabla();
        });

        view.getBtnAnterior().addActionListener(e -> {
            if (page > 1) {
                page--;
                view.getSpPagina().setValue(page);
                cargarTabla();
            }
        });

        view.getBtnSiguiente().addActionListener(e -> {
            page++;
            view.getSpPagina().setValue(page);
            cargarTabla();
        });

        view.getSpPagina().addChangeListener(e -> {
            Object v = view.getSpPagina().getValue();
            try {
                int p = Integer.parseInt(v.toString());
                if (p < 1) p = 1;
                page = p;
                cargarTabla();
            } catch (NumberFormatException ignore) {}
        });

        view.getBtnNuevo().addActionListener(e -> {
            limpiarFormulario();
            editId = null;
            view.getTxtNombres().requestFocus();
        });

        view.getBtnEditar().addActionListener(e -> {
            int row = view.getTblResidentes().getSelectedRow();
            if (row < 0) {
                info("Selecciona un registro para editar");
                return;
            }
            Residente r = tableModel.getAt(row);
            llenarFormulario(r);
            editId = r.getId();
        });

        view.getBtnEliminar().addActionListener(e -> {
            int row = view.getTblResidentes().getSelectedRow();
            if (row < 0) {
                info("Selecciona un registro para eliminar");
                return;
            }
            Residente r = tableModel.getAt(row);
            int opt = JOptionPane.showConfirmDialog(view,
                    "¿Inactivar al residente: " + r.getNombres() + " " + r.getApellidos() + "?",
                    "Confirmar", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                try {
                    service.eliminar(r.getId());
                    cargarTabla();
                    limpiarFormulario();
                    editId = null;
                } catch (Exception ex) {
                    error("Error al eliminar: " + ex.getMessage());
                }
            }
        });

        view.getBtnGuardar().addActionListener(e -> {
            try {
                Residente r = leerFormulario();
                if (editId == null) {
                    long id = service.crear(r);
                    info("Creado con ID: " + id);
                } else {
                    r.setId(editId);
                    service.actualizar(r);
                    info("Actualizado");
                }
                cargarTabla();
                limpiarFormulario();
                editId = null;
                view.getTblResidentes().clearSelection();
            } catch (Exception ex) {
                error("Error al guardar: " + ex.getMessage());
            }
        });

        view.getBtnCancelar().addActionListener(e -> {
            limpiarFormulario();
            editId = null;
            view.getTblResidentes().clearSelection();
        });

        if (view.getSpPagina().getModel().getValue() == null) {
            view.getSpPagina().setValue(1);
        }

        cargarTabla();
    }

    private void cargarTabla() {
        try {
            String texto = safe(view.getTxtBuscar().getText());
            String campo = (String) view.getCmbFiltroCampo().getSelectedItem();
            boolean soloActivos = view.getChkSoloActivos().isSelected();

            List<Residente> all = service.listar(texto, campo, soloActivos);

            int total = all.size();
            int totalPages = Math.max(1, (int) Math.ceil(total / (double) pageSize));
            if (page > totalPages) page = totalPages;
            int from = Math.max(0, (page - 1) * pageSize);
            int to = Math.min(total, from + pageSize);

            tableModel.setData(all.subList(from, to));
            view.getLblTotal().setText("Total: " + total);
            view.getLblPaginas().setText(String.valueOf(totalPages));

            view.getBtnAnterior().setEnabled(page > 1);
            view.getBtnSiguiente().setEnabled(page < totalPages);
        } catch (Exception ex) {
            error("Error al cargar: " + ex.getMessage());
        }
    }

    private void limpiarFormulario() {
        view.getTxtNombres().setText("");
        view.getTxtApellidos().setText("");
        view.getTxtFechaNac().setText("");
        if (view.getCmbSexo().getItemCount() > 0) view.getCmbSexo().setSelectedIndex(0);
        view.getTxtHabitacion().setText("");
        view.getTxtCama().setText("");
        view.getTxtAlergias().setText("");
        view.getTxtDiagnosticos().setText("");
        view.getTxtRestricciones().setText("");
        view.getTxtContactoFamiliar().setText("");
        view.getTxtTelefonoFamiliar().setText("");
        if (view.getCmbEstado().getItemCount() > 0) view.getCmbEstado().setSelectedIndex(0);
    }

    private void llenarFormulario(Residente r) {
        if (r == null) return;
        view.getTxtNombres().setText(nvl(r.getNombres()));
        view.getTxtApellidos().setText(nvl(r.getApellidos()));
        view.getTxtFechaNac().setText(r.getFechaNacimiento() == null ? "" : r.getFechaNacimiento().format(F));
        setSexoCombo(r.getSexo());
        view.getTxtHabitacion().setText(nvl(r.getHabitacion()));
        view.getTxtCama().setText(nvl(r.getCama()));
        view.getTxtAlergias().setText(nvl(r.getAlergias()));
        view.getTxtDiagnosticos().setText(nvl(r.getDiagnosticos()));
        view.getTxtRestricciones().setText(nvl(r.getRestricciones()));
        view.getTxtContactoFamiliar().setText(nvl(r.getContactoFamiliar()));
        view.getTxtTelefonoFamiliar().setText(nvl(r.getTelefonoFamiliar()));
        setEstadoCombo(r.getEstado());
    }

    private Residente leerFormulario() {
        Residente r = new Residente();
        String fechaTexto = safe(view.getTxtFechaNac().getText());
        r.setFechaTexto(fechaTexto);
        r.setEdad((int) view.getSpEdad().getValue());
        r.setNombres(safe(view.getTxtNombres().getText()));
        r.setApellidos(safe(view.getTxtApellidos().getText()));
        r.setSexo(getSexoCombo());
        r.setHabitacion(safe(view.getTxtHabitacion().getText()));
        r.setCama(safe(view.getTxtCama().getText()));
        r.setAlergias(safe(view.getTxtAlergias().getText()));
        r.setDiagnosticos(safe(view.getTxtDiagnosticos().getText()));
        r.setRestricciones(safe(view.getTxtRestricciones().getText()));
        r.setContactoFamiliar(safe(view.getTxtContactoFamiliar().getText()));
        r.setTelefonoFamiliar(safe(view.getTxtTelefonoFamiliar().getText()));
        r.setEstado(getEstadoCombo());
        r.setActivo(true);
        return r;
    }

    private Sexo getSexoCombo() {
        Object v = view.getCmbSexo().getSelectedItem();
        if (v == null) return null;
        String s = v.toString().trim().toLowerCase();
        if (s.startsWith("fem")) return Sexo.FEMENINO;
        if (s.startsWith("mas")) return Sexo.MASCULINO;
        return null;
    }

    private void setSexoCombo(Sexo sexo) {
        if (sexo == null) return;
        String target = sexo == Sexo.FEMENINO ? "Femenino" : "Masculino";
        selectItem(view.getCmbSexo(), target);
    }

    private EstadoResidente getEstadoCombo() {
        Object v = view.getCmbEstado().getSelectedItem();
        if (v == null) return EstadoResidente.ACTIVO;
        String s = v.toString().trim().toLowerCase();
        if (s.startsWith("egr")) return EstadoResidente.EGRESADO;
        if (s.startsWith("fal")) return EstadoResidente.FALLECIDO;
        return EstadoResidente.ACTIVO;
    }

    private void setEstadoCombo(EstadoResidente e) {
        if (e == null) e = EstadoResidente.ACTIVO;
        String target = switch (e) {
            case EGRESADO -> "Egresado";
            case FALLECIDO -> "Fallecido";
            default -> "Activo";
        };
        selectItem(view.getCmbEstado(), target);
    }

    private void selectItem(JComboBox<String> combo, String texto) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (texto.equalsIgnoreCase(String.valueOf(combo.getItemAt(i)))) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }


    private String nvl(String s) { return s == null ? "" : s; }
    private String safe(String s) { return s == null ? "" : s.trim(); }

    private void info(String s) {
        JOptionPane.showMessageDialog(view, s, "Info", JOptionPane.INFORMATION_MESSAGE);
    }

    private void error(String s) {
        JOptionPane.showMessageDialog(view, s, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
