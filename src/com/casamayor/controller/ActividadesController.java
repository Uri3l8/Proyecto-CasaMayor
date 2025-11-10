/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.controller;

import com.casamayor.service.ActividadService;
import com.casamayor.service.ReporteService;
import com.casamayor.ui.CasaMayorApp;

import javax.swing.*;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * @author Gerson
 * Controlador de Actividades.
 * Tabla esperada: {ID, Fecha, Actividad, Lugar, Responsable, Cupo, Asistentes}.
 */
public class ActividadesController {

    private final CasaMayorApp view;
    private final ActividadService actividadService;
    private final ReporteService reporteService = new ReporteService(); // sugerencias de Turnos

    private int paginaActual = 1;
    private final int pageSize = 20;
    private int totalRegistros = 0;
    private int totalPaginas = 1;

    private static final DateTimeFormatter DF  = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public ActividadesController(CasaMayorApp view) {
        this.view = view;
        this.actividadService = new ActividadService();
    }

    public void init() {
        view.getBtnNuevaAct().addActionListener(e -> onNueva());
        view.getBtnEditarAct().addActionListener(e -> onEditar());
        view.getBtnEliminarAct().addActionListener(e -> onEliminar());

        view.getBtnBuscarAct().addActionListener(e -> { paginaActual = 1; cargarTabla(); });
        view.getCmbCategoriaA().addActionListener(e -> { paginaActual = 1; cargarTabla(); });
        view.getTxtFechaA().addActionListener(e -> { paginaActual = 1; cargarTabla(); });

        view.getBtnAnteriorA().addActionListener(e -> {
            if (paginaActual > 1) { paginaActual--; sincronizarSpinnerPagina(); cargarTabla(); }
        });
        view.getBtnSiguienteA().addActionListener(e -> {
            if (paginaActual < totalPaginas) { paginaActual++; sincronizarSpinnerPagina(); cargarTabla(); }
        });
        view.getSpPaginaA().addChangeListener(e -> {
            int p = (int) view.getSpPaginaA().getValue();
            if (p < 1) p = 1;
            if (p > totalPaginas) p = totalPaginas;
            if (p != paginaActual) { paginaActual = p; cargarTabla(); }
        });
        view.getSpPaginaA().setModel(new SpinnerNumberModel(1, 1, 1, 1));

        cargarTabla();
    }

    private void onNueva() {
        ActividadFormData data = showActividadDialog(null);
        if (data == null) return;
        try {
            long id = actividadService.crear(
                data.fecha,
                data.categoria,
                data.actividad,
                data.lugar,
                data.responsableId,
                data.responsableNombre,  // nombre libre
                data.cupo,
                data.asistentes
            );
            JOptionPane.showMessageDialog(view, "Creado con ID: " + id, "Info", JOptionPane.INFORMATION_MESSAGE);
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Error al crear: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEditar() {
        int row = view.getTblActividades().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Seleccione una actividad.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Long id = (Long) view.getTblActividades().getValueAt(row, 0);

        String fechaStr   = asString(view.getTblActividades().getValueAt(row, 1));
        String actividad  = asString(view.getTblActividades().getValueAt(row, 2));
        String lugar      = asString(view.getTblActividades().getValueAt(row, 3));
        String respNombre = asString(view.getTblActividades().getValueAt(row, 4));
        Integer cupo      = asInteger(view.getTblActividades().getValueAt(row, 5));
        Integer asis      = asInteger(view.getTblActividades().getValueAt(row, 6));

        String categoria = leerCategoria();

        ActividadFormData seed = new ActividadFormData();
        seed.fecha             = parseFechaHoraEditable(fechaStr);
        seed.categoria         = categoria;
        seed.actividad         = actividad;
        seed.lugar             = lugar;
        seed.responsableId     = null;
        seed.responsableNombre = respNombre;
        seed.cupo              = cupo == null ? 0 : cupo;
        seed.asistentes        = asis == null ? 0 : asis;

        ActividadFormData data = showActividadDialog(seed);
        if (data == null) return;

        try {
            actividadService.actualizar(
                id,
                data.fecha,
                data.categoria,
                data.actividad,
                data.lugar,
                data.responsableId,
                data.responsableNombre, // nombre libre
                data.cupo,
                data.asistentes
            );
            JOptionPane.showMessageDialog(view, "Actualizado", "Info", JOptionPane.INFORMATION_MESSAGE);
            cargarTabla();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(view, "Error al actualizar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onEliminar() {
        int row = view.getTblActividades().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Seleccione una actividad.", "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        Long id = (Long) view.getTblActividades().getValueAt(row, 0);
        int op = JOptionPane.showConfirmDialog(view, "¿Eliminar la actividad seleccionada?", "Confirmar",
                                               JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            try {
                actividadService.eliminar(id);
                cargarTabla();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(view, "Error al eliminar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void cargarTabla() {
        String categoria = leerCategoria();
        LocalDate fecha  = leerFecha();
        int offset = (paginaActual - 1) * pageSize;

        totalRegistros = actividadService.contar(categoria, fecha);
        totalPaginas = Math.max(1, (int) Math.ceil(totalRegistros / (double) pageSize));
        if (paginaActual > totalPaginas) {
            paginaActual = totalPaginas;
            offset = (paginaActual - 1) * pageSize;
        }

        List<Object[]> filas = actividadService.listar(categoria, fecha, offset, pageSize);

        DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Fecha", "Actividad", "Lugar", "Responsable", "Cupo", "Asistentes"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0 -> Long.class;
                    case 5, 6 -> Integer.class;
                    default -> String.class;
                };
            }
        };
        for (Object[] f : filas) {
            // f[1] viene como LocalDateTime; se formatea a String para la tabla
            Object fechaTxt = (f[1] instanceof LocalDateTime ldt) ? ldt.format(DTF) : (f[1] == null ? "" : f[1].toString());
            model.addRow(new Object[]{ f[0], fechaTxt, f[2], f[3], f[4], f[5], f[6] });
        }

        view.getTblActividades().setModel(model);
        actualizarEtiquetasPaginacion();
        sincronizarSpinnerPagina();
    }

    private String leerCategoria() {
        Object sel = view.getCmbCategoriaA().getSelectedItem();
        if (sel == null) return null;
        String s = sel.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private LocalDate leerFecha() {
        String t = view.getTxtFechaA().getText();
        if (t == null) return null;
        t = t.trim();
        if (t.isEmpty()) return null;
        try { return LocalDate.parse(t, DF); }
        catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(view, "Fecha inválida. Formato esperado: yyyy-MM-dd");
            return null;
        }
    }

    private void actualizarEtiquetasPaginacion() {
        view.getLblTotalAct().setText(String.valueOf(totalRegistros));
        view.getLblPaginasA().setText(paginaActual + " / " + totalPaginas);
    }

    private void sincronizarSpinnerPagina() {
        int max = Math.max(1, totalPaginas);
        int val = Math.min(Math.max(1, paginaActual), max);
        SpinnerNumberModel m = (SpinnerNumberModel) view.getSpPaginaA().getModel();
        m.setMaximum(max);
        m.setMinimum(1);
        if (((Number) m.getNumber()).intValue() != val) m.setValue(val);
    }

    // Diálogo con combo editable para responsable_nombre + sugerencias desde Turnos
    private ActividadFormData showActividadDialog(ActividadFormData seed) {
        JTextField txtFechaHora = new JTextField();
        JTextField txtCategoria = new JTextField();
        JTextField txtActividad = new JTextField();
        JTextField txtLugar     = new JTextField();

        JTextField        txtRespId     = new JTextField();
        JComboBox<String> cmbRespNombre = new JComboBox<>();
        cmbRespNombre.setEditable(true);

        try {
            for (String n : reporteService.listarResponsablesSugeridos()) {
                if (n != null) {
                    String t = n.trim();
                    if (!t.isEmpty()) cmbRespNombre.addItem(t);
                }
            }
        } catch (RuntimeException ignore) { }

        JSpinner spCupo  = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));
        JSpinner spAsist = new JSpinner(new SpinnerNumberModel(0, 0, 10000, 1));

        String catFiltro = leerCategoria();
        txtFechaHora.setText((seed == null || seed.fecha == null)
                ? LocalDateTime.now().format(DTF)
                : seed.fecha.format(DTF));
        txtCategoria.setText(seed == null ? (catFiltro == null ? "" : catFiltro) : nvl(seed.categoria));
        txtActividad.setText(seed == null ? "" : nvl(seed.actividad));
        txtLugar.setText(seed == null ? "" : nvl(seed.lugar));
        txtRespId.setText(seed == null || seed.responsableId == null ? "" : String.valueOf(seed.responsableId));
        if (seed != null && seed.responsableNombre != null) cmbRespNombre.setSelectedItem(seed.responsableNombre);
        spCupo.setValue(seed == null ? 0 : seed.cupo);
        spAsist.setValue(seed == null ? 0 : seed.asistentes);

        cmbRespNombre.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                SwingUtilities.invokeLater(() -> cmbRespNombre.setPopupVisible(true));
            }
        });

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Fecha/Hora (yyyy-MM-dd HH:mm):"), c);
        c.gridx = 1; form.add(txtFechaHora, c);

        c.gridx = 0; c.gridy++; form.add(new JLabel("Categoría:"), c);
        c.gridx = 1; form.add(txtCategoria, c);

        c.gridx = 0; c.gridy++; form.add(new JLabel("Actividad:"), c);
        c.gridx = 1; form.add(txtActividad, c);

        c.gridx = 0; c.gridy++; form.add(new JLabel("Lugar:"), c);
        c.gridx = 1; form.add(txtLugar, c);

        c.gridx = 0; c.gridy++; form.add(new JLabel("Responsable (ID, opcional):"), c);
        c.gridx = 1; form.add(txtRespId, c);

        c.gridx = 0; c.gridy++; form.add(new JLabel("Responsable (Nombre, opcional):"), c);
        c.gridx = 1; form.add(cmbRespNombre, c);

        c.gridx = 0; c.gridy++; form.add(new JLabel("Cupo:"), c);
        c.gridx = 1; form.add(spCupo, c);

        c.gridx = 0; c.gridy++; form.add(new JLabel("Asistentes:"), c);
        c.gridx = 1; form.add(spAsist, c);

        int op = JOptionPane.showConfirmDialog(view, form, (seed == null ? "Nueva" : "Editar") + " Actividad",
                                               JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (op != JOptionPane.OK_OPTION) return null;

        LocalDateTime fechaHora = parseFechaHora(txtFechaHora.getText());
        if (fechaHora == null) {
            JOptionPane.showMessageDialog(view, "Fecha/Hora inválida. Formato: yyyy-MM-dd HH:mm");
            return null;
        }

        ActividadFormData out = new ActividadFormData();
        out.fecha             = fechaHora;
        out.categoria         = txtCategoria.getText().trim();
        out.actividad         = txtActividad.getText().trim();
        out.lugar             = txtLugar.getText().trim();
        out.responsableId     = parseLong(txtRespId.getText());
        out.responsableNombre = textOf(cmbRespNombre);
        out.cupo              = ((Number) spCupo.getValue()).intValue();
        out.asistentes        = ((Number) spAsist.getValue()).intValue();
        return out;
    }

    // Utilitarios

    private static String nvl(String s) { return s == null ? "" : s.trim(); }

    private static String asString(Object o) { return o == null ? "" : String.valueOf(o); }

    private static Integer asInteger(Object o) {
        if (o == null) return null;
        try { return Integer.valueOf(String.valueOf(o)); } catch (Exception e) { return null; }
    }

    private static Long parseLong(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) return null;
        try { return Long.parseLong(s); } catch (NumberFormatException e) { return null; }
    }

    private static LocalDateTime parseFechaHora(String s) {
        if (s == null) return null;
        s = s.trim();
        if (s.isEmpty()) return null;
        try { return LocalDateTime.parse(s, DTF); }
        catch (DateTimeParseException e) { return null; }
    }

    private static LocalDateTime parseFechaHoraEditable(String s) {
        if (s == null || s.isBlank()) return null;
        String t = s.trim();
        try { return LocalDateTime.parse(t, DTF); }
        catch (Exception ignore) {
            try {
                LocalDate d = LocalDate.parse(t, DF);
                return d.atStartOfDay();
            } catch (Exception ex) { return null; }
        }
    }

    private static String textOf(JComboBox<String> combo) {
        if (combo == null) return null;
        Object v = combo.getEditor() != null ? combo.getEditor().getItem() : combo.getSelectedItem();
        if (v == null) return null;
        String t = v.toString().trim();
        return t.isEmpty() ? null : t;
    }

    private static class ActividadFormData {
        LocalDateTime fecha;
        String categoria;
        String actividad;
        String lugar;
        Long   responsableId;
        String responsableNombre; // nombre libre
        int cupo;
        int asistentes;
    }
}
