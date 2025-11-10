/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.controller;

import com.casamayor.ui.CasaMayorApp;
import com.casamayor.service.ReporteService;
import com.casamayor.ui.table.ReporteTableModel;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * @author Gerson
 * Controlador de Reportes.
 * Usa únicamente getters públicos de la vista.
 */
public class ReportesController {

    private final CasaMayorApp view;
    private final ReporteService reporteService;

    private final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final ReporteTableModel tableModel = new ReporteTableModel();
    private int paginaActual = 1;
    private final int pageSize = 20;
    private int totalRegistros = 0;
    private int totalPaginas = 1;

    public ReportesController(CasaMayorApp view) {
        this.view = view;
        this.reporteService = new ReporteService();
    }

    public void init() {
        // Tabla
        view.getJTable1().setModel(tableModel);

        // Filtros de Reporte
        view.getBtnGenerarRpt().addActionListener(e -> onNuevo()); // ahora abre el diálogo y crea
        view.getCmbTipoReporte().addActionListener(e -> onGenerarYListar());

        // Paginación
        view.getBtnAnteriorR().addActionListener(e -> irPaginaAnterior());
        view.getBtnSiguienteR().addActionListener(e -> irPaginaSiguiente());
        view.getSpPaginaR().addChangeListener(e -> irPaginaDesdeSpinner());

        // Botones CRUD generales: actuar solo si ReportesPanel está activo
        view.getBtnNuevo().addActionListener(e -> { if (isReportesActivo()) onNuevo(); });
        view.getBtnEditar().addActionListener(e -> { if (isReportesActivo()) onEditar(); });
        view.getBtnEliminar().addActionListener(e -> { if (isReportesActivo()) onEliminar(); });

        // Primera carga
        onGenerarYListar();
    }

    // Listado + Paginación
    private void onGenerarYListar() {
        String categoria = leerTipo(); // usamos el combo como filtro "categoria"
        LocalDate desde = parseFecha(view.getTxtDesdeR().getText());
        LocalDate hasta = parseFecha(view.getTxtHastaR().getText());

        try {
            ReporteService.Filtros f = new ReporteService.Filtros(categoria, desde, hasta, null);
            totalRegistros = reporteService.contar(f);
            totalPaginas = Math.max(1, (int) Math.ceil(totalRegistros / (double) pageSize));
            paginaActual = Math.min(paginaActual, totalPaginas);
            actualizarPaginacionUI();
            cargarTabla();
            view.getLblTotalRpt().setText(String.valueOf(totalRegistros));
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(view, "Error al generar: " + ex.getMessage());
        }
    }

    private void cargarTabla() {
        String categoria = leerTipo();
        LocalDate desde = parseFecha(view.getTxtDesdeR().getText());
        LocalDate hasta = parseFecha(view.getTxtHastaR().getText());
        int offset = (paginaActual - 1) * pageSize;

        ReporteService.Filtros f = new ReporteService.Filtros(categoria, desde, hasta, null);
        List<Object[]> filas = reporteService.listar(f, offset, pageSize);
        tableModel.setRows(filas);
    }

    private void irPaginaAnterior() {
        if (paginaActual > 1) {
            paginaActual--;
            view.getSpPaginaR().setValue(paginaActual);
            cargarTabla();
            actualizarPaginacionUI();
        }
    }

    private void irPaginaSiguiente() {
        if (paginaActual < totalPaginas) {
            paginaActual++;
            view.getSpPaginaR().setValue(paginaActual);
            cargarTabla();
            actualizarPaginacionUI();
        }
    }

    private void irPaginaDesdeSpinner() {
        Object val = view.getSpPaginaR().getValue();
        int p;
        try {
            p = (val instanceof Integer) ? (Integer) val : Integer.parseInt(String.valueOf(val));
        } catch (NumberFormatException e) {
            p = 1;
        }
        if (p < 1) p = 1;
        if (p > totalPaginas) p = totalPaginas;
        if (p != paginaActual) {
            paginaActual = p;
            cargarTabla();
            actualizarPaginacionUI();
        }
    }

    private void actualizarPaginacionUI() {
        view.getLblPaginasR().setText(paginaActual + " / " + totalPaginas);
        view.getBtnAnteriorR().setEnabled(paginaActual > 1);
        view.getBtnSiguienteR().setEnabled(paginaActual < totalPaginas);
        view.getSpPaginaR().setValue(paginaActual);
    }
    // CRUD con JDialog

    private void onNuevo() {
        if (!isReportesActivo()) return;
        FormReporteData data = mostrarDialogoReporte(null);
        if (data == null) return;
        try {
            boolean ok = reporteService.crear(data.categoria, data.fecha, data.descripcion, data.responsable);
            if (!ok) {
                JOptionPane.showMessageDialog(view, "No se pudo crear el reporte.");
                return;
            }
            onGenerarYListar();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(view, "Error al crear: " + ex.getMessage());
        }
    }

    private void onEditar() {
        if (!isReportesActivo()) return;
        int row = view.getJTable1().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Seleccione un registro.");
            return;
        }
        Long id = (Long) view.getJTable1().getValueAt(row, 0);
        String categoria = String.valueOf(view.getJTable1().getValueAt(row, 1));
        String fechaStr = String.valueOf(view.getJTable1().getValueAt(row, 2));
        String descripcion = String.valueOf(view.getJTable1().getValueAt(row, 3));
        String responsable = String.valueOf(view.getJTable1().getValueAt(row, 4));

        FormReporteData init = new FormReporteData(
                safe(categoria),
                parseOrNull(fechaStr),
                safe(descripcion),
                safe(responsable)
        );

        FormReporteData data = mostrarDialogoReporte(init);
        if (data == null) return;

        try {
            boolean ok = reporteService.actualizar(id, data.categoria, data.fecha, data.descripcion, data.responsable);
            if (!ok) {
                JOptionPane.showMessageDialog(view, "No se pudo actualizar el reporte.");
                return;
            }
            onGenerarYListar();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(view, "Error al actualizar: " + ex.getMessage());
        }
    }

    private void onEliminar() {
        if (!isReportesActivo()) return;
        int row = view.getJTable1().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Seleccione un registro.");
            return;
        }
        Long id = (Long) view.getJTable1().getValueAt(row, 0);
        int op = JOptionPane.showConfirmDialog(view, "¿Eliminar el reporte seleccionado?", "Confirmación", JOptionPane.YES_NO_OPTION);
        if (op != JOptionPane.YES_OPTION) return;

        try {
            boolean ok = reporteService.eliminar(id);
            if (!ok) {
                JOptionPane.showMessageDialog(view, "No se pudo eliminar.");
                return;
            }
            onGenerarYListar();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(view, "Error al eliminar: " + ex.getMessage());
        }
    }

    // Dialogo modal en Controller
    private static class FormReporteData {
        final String categoria;
        final LocalDate fecha;
        final String descripcion;
        final String responsable;
        FormReporteData(String categoria, LocalDate fecha, String descripcion, String responsable) {
            this.categoria = categoria;
            this.fecha = fecha;
            this.descripcion = descripcion;
            this.responsable = responsable;
        }
    }

    private FormReporteData mostrarDialogoReporte(FormReporteData init) {
        JDialog dlg = new JDialog(view, "Reporte", Dialog.ModalityType.APPLICATION_MODAL); // owner = JFrame
        dlg.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JLabel lblCategoria = new JLabel("Categoría");
        JLabel lblFecha = new JLabel("Fecha (yyyy-MM-dd)");
        JLabel lblDescripcion = new JLabel("Descripción");
        JLabel lblResponsable = new JLabel("Responsable");

        JComboBox<String> cmbCategoria = new JComboBox<>();
        cmbCategoria.setEditable(true);
        // precargar con el tipo seleccionado en filtros
        String catSel = leerTipo();
        if (catSel != null) cmbCategoria.addItem(catSel);

        JTextField txtFecha = new JTextField(10);
        JTextArea txtDescripcion = new JTextArea(4, 25);
        JScrollPane spDesc = new JScrollPane(txtDescripcion);

        JComboBox<String> cmbResponsable = new JComboBox<>();
        cmbResponsable.setEditable(true);
        // sugerencias desde Turnos
        try {
            for (String n : reporteService.listarResponsablesSugeridos()) {
                cmbResponsable.addItem(n);
            }
        } catch (RuntimeException ignore) { /* no bloquear el diálogo */ }

        if (init != null) {
            if (init.categoria != null) cmbCategoria.setSelectedItem(init.categoria);
            if (init.fecha != null) txtFecha.setText(init.fecha.format(DF));
            if (init.descripcion != null) txtDescripcion.setText(init.descripcion);
            if (init.responsable != null) cmbResponsable.setSelectedItem(init.responsable);
        } else {
            LocalDate hoy = LocalDate.now();
            txtFecha.setText(hoy.format(DF));
        }

        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4,4,4,4);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 0; form.add(lblCategoria, c);
        c.gridx = 1; c.gridy = 0; form.add(cmbCategoria, c);

        c.gridx = 0; c.gridy = 1; form.add(lblFecha, c);
        c.gridx = 1; c.gridy = 1; form.add(txtFecha, c);

        c.gridx = 0; c.gridy = 2; form.add(lblDescripcion, c);
        c.gridx = 1; c.gridy = 2; c.fill = GridBagConstraints.BOTH; form.add(spDesc, c);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridx = 0; c.gridy = 3; form.add(lblResponsable, c);
        c.gridx = 1; c.gridy = 3; form.add(cmbResponsable, c);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.add(btnGuardar);
        acciones.add(btnCancelar);

        JPanel content = new JPanel(new BorderLayout(8,8));
        content.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        content.add(form, BorderLayout.CENTER);
        content.add(acciones, BorderLayout.SOUTH);

        dlg.setContentPane(content);
        dlg.pack();
        dlg.setLocationRelativeTo(view);

        final FormReporteData[] result = new FormReporteData[1];

        btnGuardar.addActionListener(ev -> {
            String cat = textOf(cmbCategoria);
            String fec = txtFecha.getText() == null ? "" : txtFecha.getText().trim();
            String des = txtDescripcion.getText() == null ? null : txtDescripcion.getText().trim();
            String resp = textOf(cmbResponsable);

            if (cat == null) { JOptionPane.showMessageDialog(dlg, "Categoría es obligatoria."); return; }
            LocalDate fecha = parseFechaForDialog(dlg, fec);
            if (fecha == null) return;

            result[0] = new FormReporteData(cat, fecha, norm(des), norm(resp));
            dlg.dispose();
        });

        btnCancelar.addActionListener(ev -> { result[0] = null; dlg.dispose(); });

        dlg.setVisible(true);
        return result[0];
    }

    // Helpers
    private boolean isReportesActivo() {
        return view.getReportesPanel() != null && view.getReportesPanel().isShowing();
    }

    private String leerTipo() {
        Object sel = view.getCmbTipoReporte().getSelectedItem();
        if (sel == null) return null;
        String s = sel.toString().trim();
        return s.isEmpty() ? null : s;
    }

    private LocalDate parseFecha(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return null;
        try {
            return LocalDate.parse(t, DF);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(view, "Fecha inválida: " + t + " (yyyy-MM-dd)");
            return null;
        }
    }

    private LocalDate parseOrNull(String s) {
        try { return LocalDate.parse(s, DF); } catch (Exception e) { return null; }
    }

    private LocalDate parseFechaForDialog(Component parent, String t) {
        if (t == null || t.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "Fecha es obligatoria (yyyy-MM-dd).");
            return null;
        }
        try {
            return LocalDate.parse(t, DF);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(parent, "Fecha inválida: " + t + " (yyyy-MM-dd).");
            return null;
        }
    }

    private static String norm(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static String safe(String s) { return (s == null) ? null : s.trim(); }

    private static String textOf(JComboBox<String> combo) {
        Object v = combo.getEditor().getItem();
        if (v == null) return null;
        String t = v.toString().trim();
        return t.isEmpty() ? null : t;
    }
}
