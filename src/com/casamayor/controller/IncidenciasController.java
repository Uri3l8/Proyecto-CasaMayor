/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.controller;

import com.casamayor.ui.CasaMayorApp;
import com.casamayor.service.IncidenciaService;
import com.casamayor.service.ResidenteService;
import com.casamayor.model.Residente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.SpinnerNumberModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Gerson
 * Controlador de Incidencias.
 * Usa únicamente getters públicos de la vista.
 */
public class IncidenciasController {

    private final CasaMayorApp view;
    private final IncidenciaService incidenciaService;
    private final ResidenteService residenteService = new ResidenteService();

    // Paginación
    private int paginaActual = 1;
    private final int pageSize = 20;
    private int totalRegistros = 0;
    private int totalPaginas = 1;

    // Formatos de fecha
    private static final DateTimeFormatter DF  = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public IncidenciasController(CasaMayorApp view) {
        this.view = view;
        this.incidenciaService = new IncidenciaService();
    }

    public void init() {
        // CRUD
        prepararCombosIncidencias();
                
        view.getBtnNuevaInc().addActionListener(e -> onNueva());
        view.getBtnEditarInc().addActionListener(e -> onEditar());
        view.getBtnEliminarInc().addActionListener(e -> onEliminar()); // pendiente

        // Filtros
        view.getBtnBuscarInc().addActionListener(e -> { paginaActual = 1; cargarTabla(); });
        view.getCmbSeveridad().addActionListener(e -> { paginaActual = 1; cargarTabla(); });
        view.getCmbEstadoInc().addActionListener(e -> { paginaActual = 1; cargarTabla(); });
        view.getTxtDesdeI().addActionListener(e -> { paginaActual = 1; cargarTabla(); });
        view.getTxtHastaI().addActionListener(e -> { paginaActual = 1; cargarTabla(); });

        // Paginación
        view.getBtnAnteriorI().addActionListener(e -> {
            if (paginaActual > 1) { paginaActual--; sincronizarSpinnerPagina(); cargarTabla(); }
        });
        view.getBtnSiguienteI().addActionListener(e -> {
            if (paginaActual < totalPaginas) { paginaActual++; sincronizarSpinnerPagina(); cargarTabla(); }
        });
        view.getSpPaginaI().addChangeListener(e -> {
            int p = (int) view.getSpPaginaI().getValue();
            if (p < 1) p = 1;
            if (p > totalPaginas) p = totalPaginas;
            if (p != paginaActual) { paginaActual = p; cargarTabla(); }
        });

        // Config inicial
        view.getSpPaginaI().setModel(new SpinnerNumberModel(1, 1, 1, 1));
        view.getTblIncidencias().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        cargarTabla();
    }
private void prepararCombosIncidencias() {
    JComboBox<String> cmbSev = view.getCmbSeveridad();
    JComboBox<String> cmbEst = view.getCmbEstadoInc();

    // Inserta "Todos" si no existe ya en la posición 0
    if (cmbSev.getItemCount() == 0 || !"Todos".equalsIgnoreCase(String.valueOf(cmbSev.getItemAt(0)))) {
        cmbSev.insertItemAt("Todos", 0);
    }
    if (cmbEst.getItemCount() == 0 || !"Todos".equalsIgnoreCase(String.valueOf(cmbEst.getItemAt(0)))) {
        cmbEst.insertItemAt("Todos", 0);
    }
    // Selecciona "Todos" para no filtrar
    cmbSev.setSelectedIndex(0);
    cmbEst.setSelectedIndex(0);

    // Limpia fechas (para no filtrar por rango)
    view.getTxtDesdeI().setText("");
    view.getTxtHastaI().setText("");
}
    // Acciones CRUD 

    private void onNueva() {
        IncidenciaFormData data = mostrarDialogoIncidencia(null, null, null, null, null, null);
        if (data != null) {
            boolean ok = incidenciaService.crear(
                    data.fechaHora,
                    data.tipo,
                    data.severidad,
                    data.descripcion,
                    data.residente,
                    data.estado
            );
            if (ok) {
                JOptionPane.showMessageDialog(view, "Incidencia creada.");
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(view, "No se pudo crear la incidencia. Verifica la tabla/columnas.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEditar() {
        int row = view.getTblIncidencias().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Seleccione una incidencia.");
            return;
        }
        // Columnas: 0 ID, 1 Fecha/Hora, 2 Tipo, 3 Severidad, 4 Descripción, 5 Residente, 6 Estado
        Long id = asLong(view.getTblIncidencias().getValueAt(row, 0));
        LocalDateTime fechaHora = parseLDT(String.valueOf(view.getTblIncidencias().getValueAt(row, 1)));
        String tipo = safeStr(view.getTblIncidencias().getValueAt(row, 2));
        String severidad = safeStr(view.getTblIncidencias().getValueAt(row, 3));
        String descripcion = safeStr(view.getTblIncidencias().getValueAt(row, 4));
        String residente = safeStr(view.getTblIncidencias().getValueAt(row, 5));
        String estado = safeStr(view.getTblIncidencias().getValueAt(row, 6));

        IncidenciaFormData data = mostrarDialogoIncidencia(fechaHora, tipo, severidad, descripcion, residente, estado);
        if (data != null) {
            boolean ok = incidenciaService.actualizar(
                    id,
                    data.fechaHora,
                    data.tipo,
                    data.severidad,
                    data.descripcion,
                    data.residente,
                    data.estado
            );
            if (ok) {
                JOptionPane.showMessageDialog(view, "Incidencia actualizada.");
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(view, "No se pudo actualizar. Verifica la tabla/columnas.",
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void onEliminar() {
        JOptionPane.showMessageDialog(view, "Eliminar incidencia: pendiente de implementación.");
    }

    // Tabla + Filtros 

    private void cargarTabla() {
        String severidad = leerCombo(view.getCmbSeveridad());
        String estado    = leerCombo(view.getCmbEstadoInc());
        LocalDate desde  = leerFecha(view.getTxtDesdeI());
        LocalDate hasta  = leerFecha(view.getTxtHastaI());
        int offset = (paginaActual - 1) * pageSize;

        totalRegistros = incidenciaService.contar(severidad, estado, desde, hasta);
        totalPaginas = Math.max(1, (int) Math.ceil(totalRegistros / (double) pageSize));

        if (paginaActual > totalPaginas) {
            paginaActual = totalPaginas;
            offset = (paginaActual - 1) * pageSize;
        }

        List<Object[]> filas = incidenciaService.listar(severidad, estado, desde, hasta, offset, pageSize);

        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Fecha/Hora", "Tipo", "Severidad", "Descripción", "Residente", "Estado"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Long.class : String.class;
            }
        };

        for (Object[] f : filas) {
            if (f != null && f.length >= 7) {
                model.addRow(new Object[]{ f[0], f[1], f[2], f[3], f[4], f[5], f[6] });
            }
        }

        view.getTblIncidencias().setModel(model);
        if (model.getRowCount() > 0) {
            view.getTblIncidencias().setRowSelectionInterval(0, 0);
        }
        actualizarEtiquetasPaginacion();
        sincronizarSpinnerPagina();
    }

    //  Utilidades GUI/Parse

    private String leerCombo(JComboBox<?> combo) {
        Object sel = combo.getSelectedItem();
        if (sel == null) return null;
        String s = sel.toString().trim();
        // Trata "Todos/Todas/Seleccione..." como null para no filtrar de más
        if (s.isEmpty()
                || s.equalsIgnoreCase("todos")
                || s.equalsIgnoreCase("todas")
                || s.startsWith("Seleccione")) {
            return null;
        }
        return s;
    }

    private LocalDate leerFecha(JTextField campo) {
        String t = campo.getText();
        if (t == null) return null;
        t = t.trim();
        if (t.isEmpty()) return null;
        try {
            return LocalDate.parse(t, DF);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(view, "Fecha inválida. Formato: yyyy-MM-dd");
            return null;
        }
    }

    private void actualizarEtiquetasPaginacion() {
        view.getLblTotalInc().setText(String.valueOf(totalRegistros));
        view.getLblPaginasI().setText(paginaActual + " / " + totalPaginas);
    }

    private void sincronizarSpinnerPagina() {
        int max = Math.max(1, totalPaginas);
        int val = Math.min(Math.max(1, paginaActual), max);
        SpinnerNumberModel m = (SpinnerNumberModel) view.getSpPaginaI().getModel();
        m.setMaximum(max);
        m.setMinimum(1);
        if ((int) m.getNumber() != val) {
            m.setValue(val);
        }
    }

    private static String safeStr(Object o) { return o == null ? "" : String.valueOf(o); }

    private static Long asLong(Object o) {
        if (o instanceof Long) return (Long) o;
        if (o instanceof Integer) return ((Integer) o).longValue();
        try { return Long.parseLong(String.valueOf(o)); } catch (Exception e) { return null; }
    }

    private LocalDateTime parseLDT(String txt) {
        if (txt == null || txt.trim().isEmpty()) return null;
        try { return LocalDateTime.parse(txt.trim(), DTF); }
        catch (Exception e) { return null; }
    }

    // Diálogo embebido para Nuevo/Editar
    private IncidenciaFormData mostrarDialogoIncidencia(
            LocalDateTime fechaHoraInit,
            String tipoInit,
            String severidadInit,
            String descripcionInit,
            String residenteInit,
            String estadoInit
    ) {
        final JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(view), "Incidencia", Dialog.ModalityType.APPLICATION_MODAL);
        dlg.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        JTextField txtFechaHora     = new JTextField(16);
        JComboBox<String> cmbTipo   = new JComboBox<>(new String[]{"Médica", "Comportamental", "Higiene", "Caída", "Otro"});
        JComboBox<String> cmbSeveridad = new JComboBox<>(new String[]{"Baja", "Media", "Alta"});
        JTextArea txtDescripcion    = new JTextArea(5, 20);
        JComboBox<String> cmbResidente = new JComboBox<>(cargarResidentesActivos());
        JComboBox<String> cmbEstado    = new JComboBox<>(new String[]{"Abierta", "Cerrada"});

        txtFechaHora.setText((fechaHoraInit == null ? LocalDateTime.now() : fechaHoraInit).format(DTF));
        if (tipoInit != null) cmbTipo.setSelectedItem(tipoInit);
        if (severidadInit != null) cmbSeveridad.setSelectedItem(severidadInit);
        if (descripcionInit != null) txtDescripcion.setText(descripcionInit);
        if (residenteInit != null) cmbResidente.setSelectedItem(residenteInit);
        if (cmbResidente.getItemCount() > 0 && cmbResidente.getSelectedIndex() < 0) cmbResidente.setSelectedIndex(0);
        if (estadoInit != null) cmbEstado.setSelectedItem(estadoInit);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Fecha/Hora (yyyy-MM-dd HH:mm)"), c);
        c.gridx = 1; c.gridy = row++; panel.add(txtFechaHora, c);

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Tipo"), c);
        c.gridx = 1; c.gridy = row++; panel.add(cmbTipo, c);

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Severidad"), c);
        c.gridx = 1; c.gridy = row++; panel.add(cmbSeveridad, c);

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Descripción"), c);
        c.gridx = 1; c.gridy = row++; panel.add(new JScrollPane(txtDescripcion), c);

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Residente"), c);
        c.gridx = 1; c.gridy = row++; panel.add(cmbResidente, c);

        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Estado"), c);
        c.gridx = 1; c.gridy = row++; panel.add(cmbEstado, c);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnOk = new JButton("Guardar");
        JButton btnCancel = new JButton("Cancelar");
        botones.add(btnOk);
        botones.add(btnCancel);

        JPanel root = new JPanel(new BorderLayout());
        root.add(panel, BorderLayout.CENTER);
        root.add(botones, BorderLayout.SOUTH);
        dlg.setContentPane(root);
        dlg.pack();
        dlg.setLocationRelativeTo(view);

        final IncidenciaFormData[] result = new IncidenciaFormData[1];

        btnOk.addActionListener(ev -> {
            LocalDateTime fh;
            try { fh = LocalDateTime.parse(txtFechaHora.getText().trim(), DTF); }
            catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "Fecha/Hora inválida. Formato: yyyy-MM-dd HH:mm"); return; }

            String tipo = String.valueOf(cmbTipo.getSelectedItem());
            String sev  = String.valueOf(cmbSeveridad.getSelectedItem());
            String desc = txtDescripcion.getText().trim();
            String res  = String.valueOf(cmbResidente.getSelectedItem());
            String est  = String.valueOf(cmbEstado.getSelectedItem());

            if (desc.isEmpty()) { JOptionPane.showMessageDialog(dlg, "La descripción es obligatoria."); return; }
            if (res == null || res.trim().isEmpty()) { JOptionPane.showMessageDialog(dlg, "Seleccione un residente."); return; }

            result[0] = new IncidenciaFormData(fh, tipo, sev, desc, res, est);
            dlg.dispose();
        });

        btnCancel.addActionListener(ev -> { result[0] = null; dlg.dispose(); });

        dlg.setVisible(true);
        return result[0];
    }

    // Carga residentes activos como "ID - Nombre Apellido" para el combo
    private String[] cargarResidentesActivos() {
        try {
            List<Residente> lista = residenteService.listar("", null, true);
            List<String> items = new ArrayList<>();
            for (Residente r : lista) {
                String nombre = r.getNombres() == null ? "" : r.getNombres().trim();
                String ap     = r.getApellidos() == null ? "" : r.getApellidos().trim();
                String idTxt  = r.getId() == null ? "" : String.valueOf(r.getId());
                items.add((idTxt + " - " + nombre + " " + ap).trim());
            }
            return items.toArray(new String[0]);
        } catch (Exception ex) {
            return new String[0];
        }
    }

    // Estructura de datos del diálogo
    private static class IncidenciaFormData {
        final LocalDateTime fechaHora;
        final String tipo;
        final String severidad;
        final String descripcion;
        final String residente;
        final String estado;
        IncidenciaFormData(LocalDateTime fechaHora, String tipo, String severidad,
                           String descripcion, String residente, String estado) {
            this.fechaHora = fechaHora;
            this.tipo = tipo;
            this.severidad = severidad;
            this.descripcion = descripcion;
            this.residente = residente;
            this.estado = estado;
        }
    }
}
