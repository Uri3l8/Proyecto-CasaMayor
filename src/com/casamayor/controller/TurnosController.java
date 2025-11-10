/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.controller;

import com.casamayor.ui.CasaMayorApp;
import com.casamayor.service.TurnoService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.SpinnerNumberModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * @author Gerson
 * Controlador de Turnos.
 * Usa únicamente getters públicos de la vista.
 */
public class TurnosController {

    private final CasaMayorApp view;
    private final TurnoService turnoService;

    // Paginación
    private int paginaActual = 1;
    private final int pageSize = 20;
    private int totalRegistros = 0;
    private int totalPaginas = 1;

    private static final DateTimeFormatter DF = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TF = DateTimeFormatter.ofPattern("HH:mm");
    
    public TurnosController(CasaMayorApp view) {
        this.view = view;
        this.turnoService = new TurnoService();
    }

    /** Inicializa listeners y carga la tabla inicial. */
    public void init() {
        // CRUD
        view.getBtnNuevoTurno().addActionListener(e -> onNuevo());
        view.getBtnEditarTurno().addActionListener(e -> onEditar());
        view.getBtnEliminarTurno().addActionListener(e -> onEliminar());

        // Filtros
        view.getBtnBuscarTurnos().addActionListener(e -> { paginaActual = 1; cargarTabla(); });
        view.getCmbTipoTurno().addActionListener(e -> { paginaActual = 1; cargarTabla(); });
        view.getTxtDesde().addActionListener(e -> { paginaActual = 1; cargarTabla(); });
        view.getTxtHasta().addActionListener(e -> { paginaActual = 1; cargarTabla(); });

        // Paginación
        view.getBtnAnteriorT().addActionListener(e -> {
            if (paginaActual > 1) {
                paginaActual--;
                sincronizarSpinnerPagina();
                cargarTabla();
            }
        });
        view.getBtnSiguienteT().addActionListener(e -> {
            if (paginaActual < totalPaginas) {
                paginaActual++;
                sincronizarSpinnerPagina();
                cargarTabla();
            }
        });
        view.getSpPaginaT().addChangeListener(e -> {
            int p = (int) view.getSpPaginaT().getValue();
            if (p < 1) p = 1;
            if (p > totalPaginas) p = totalPaginas;
            if (p != paginaActual) {
                paginaActual = p;
                cargarTabla();
            }         
        });

        // Selección única
        view.getTblTurnos().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
         // DEBUG: confirmar qué JTable está usando Turnos
javax.swing.JTable t = view.getTblTurnos();
System.out.println("[DEBUG Turnos] name=" + (t.getName()==null? "(sin name)" : t.getName())
    + " clase=" + t.getClass().getName()
    + " hash=" + System.identityHashCode(t));

        cargarTabla();
    }
    private LocalDateTime[] calcularRango(LocalDate fecha, String tipo) {
    if (fecha == null) fecha = LocalDate.now();
    String t = (tipo == null ? "" : tipo.trim().toLowerCase());
    LocalDateTime inicio, fin;

    if (t.startsWith("ma")) {          // Mañana
        inicio = fecha.atTime(6, 0);
        fin    = fecha.atTime(14, 0);
    } else if (t.startsWith("ta")) {   // Tarde
        inicio = fecha.atTime(14, 0);
        fin    = fecha.atTime(22, 0);
    } else if (t.startsWith("no")) {   // Noche
        inicio = fecha.atTime(22, 0);
        fin    = fecha.plusDays(1).atTime(6, 0);
    } else {                           // Extra (default)
        inicio = fecha.atTime(8, 0);
        fin    = fecha.atTime(12, 0);
    }
    return new LocalDateTime[]{ inicio, fin };
}
    // Acciones 
  private void onNuevo() {
    TurnoFormData form = mostrarDialogoTurno(LocalDate.now(), "Mañana", null, "Programado");
    if (form == null) return;

    String encargadoNombre = (form.empleadoNombre == null || form.empleadoNombre.isBlank())
            ? null : form.empleadoNombre.trim();

    LocalDateTime inicio = buildInicio(form.fecha, form.inicio);
    LocalDateTime fin    = buildFin(form.fecha, form.inicio, form.fin);

    // empleadoId = null -> el servicio resolverá por nombre o aplicará DEFAULT (1L)
    boolean ok = turnoService.crear(inicio, fin, form.tipo, null, encargadoNombre, form.estado);
    if (ok) cargarTabla();
}

private void onEditar() {
    int row = view.getTblTurnos().getSelectedRow();
    if (row < 0) return;

    Long id = asLong(view.getTblTurnos().getValueAt(row, 0));
    TurnoFormData form = mostrarDialogoTurno(null, null, null, "Programado");
    if (form == null) return;

    String encargadoNombre = (form.empleadoNombre == null || form.empleadoNombre.isBlank())
            ? null : form.empleadoNombre.trim();

    LocalDateTime inicio = buildInicio(form.fecha, form.inicio);
    LocalDateTime fin    = buildFin(form.fecha, form.inicio, form.fin);

    boolean ok = turnoService.actualizar(id, inicio, fin, form.tipo, null, encargadoNombre, form.estado);
    if (ok) cargarTabla();
}

    private void onEliminar() {
        int row = view.getTblTurnos().getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(view, "Seleccione un turno.");
            return;
        }
        Long id = asLong(view.getTblTurnos().getValueAt(row, 0));
        int op = JOptionPane.showConfirmDialog(view, "¿Eliminar el turno seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (op == JOptionPane.YES_OPTION) {
            if (turnoService.eliminar(id)) {
                cargarTabla();
            } else {
                JOptionPane.showMessageDialog(view, "No se pudo eliminar.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    //  Tabla + Filtros 
    private void cargarTabla() {
    String tipo = null;               //forzar sin filtro de tipo
    LocalDate desde = null, hasta = null; // <-- sin rango de fechas
    int offset = (paginaActual - 1) * pageSize;

    try {
        totalRegistros = turnoService.contar(tipo, desde, hasta);
        totalPaginas = Math.max(1, (int) Math.ceil(totalRegistros / (double) pageSize));
        if (paginaActual > totalPaginas) {
            paginaActual = totalPaginas;
            offset = (paginaActual - 1) * pageSize;
        }

        List<Object[]> filas = turnoService.listar(tipo, desde, hasta, offset, pageSize);

        // DEBUG rápido en UI para saber cuántas filas regresó el DAO
        // JOptionPane.showMessageDialog(view, "Filas recibidas: " + (filas == null ? 0 : filas.size()));
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Fecha", "Inicio", "Fin", "Tipo", "Encargado", "Estado"}, 0
        ) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) { return columnIndex == 0 ? Long.class : String.class; }
        };

        if (filas != null) {
            for (Object[] f : filas) {
                if (f != null && f.length >= 7) {
                    model.addRow(new Object[]{ f[0], f[1], f[2], f[3], f[4], f[5], f[6] });
                }
            }
        }

        view.getTblTurnos().setModel(model);
        actualizarEtiquetasPaginacion();
        sincronizarSpinnerPagina();
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(view, "Error al cargar tabla: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}

    //  Diálogo 
    private TurnoFormData mostrarDialogoTurno(
        LocalDate fechaInit,
        String tipoInit,
        String empleadoNombreInit,
        String estadoInit
) {
    final JDialog dlg = new JDialog(SwingUtilities.getWindowAncestor(view), "Turno", Dialog.ModalityType.APPLICATION_MODAL);
    dlg.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

    JTextField txtFecha = new JTextField(10);
    JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"Mañana", "Tarde", "Noche", "Extra"});
    JTextField txtInicio = new JTextField(5);
    JTextField txtFin = new JTextField(5);
    JTextField txtEmpleado = new JTextField(18); // opcional
    JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"Programado", "Activo", "Cerrado"});

    txtFecha.setText((fechaInit == null ? LocalDate.now() : fechaInit).format(DF));
    if (tipoInit != null) cmbTipo.setSelectedItem(tipoInit);
    if (empleadoNombreInit != null) txtEmpleado.setText(empleadoNombreInit);
    if (estadoInit != null) cmbEstado.setSelectedItem(estadoInit);

    Runnable setHorasPorTipo = () -> {
        String t = String.valueOf(cmbTipo.getSelectedItem()).toLowerCase();
        if (t.startsWith("ma")) { txtInicio.setText("06:00"); txtFin.setText("14:00"); }
        else if (t.startsWith("ta")) { txtInicio.setText("14:00"); txtFin.setText("22:00"); }
        else if (t.startsWith("no")) { txtInicio.setText("22:00"); txtFin.setText("06:00"); }
        else { txtInicio.setText("08:00"); txtFin.setText("12:00"); }
    };
    setHorasPorTipo.run();
    cmbTipo.addActionListener(e -> setHorasPorTipo.run());

    JPanel panel = new JPanel(new GridBagLayout());
    GridBagConstraints c = new GridBagConstraints();
    c.insets = new Insets(6,6,6,6);
    c.anchor = GridBagConstraints.WEST;
    c.fill = GridBagConstraints.HORIZONTAL;

    int row = 0;
    c.gridx=0; c.gridy=row; panel.add(new JLabel("Fecha (yyyy-MM-dd)"), c);
    c.gridx=1; c.gridy=row++; panel.add(txtFecha, c);

    c.gridx=0; c.gridy=row; panel.add(new JLabel("Tipo"), c);
    c.gridx=1; c.gridy=row++; panel.add(cmbTipo, c);

    c.gridx=0; c.gridy=row; panel.add(new JLabel("Inicio (HH:mm)"), c);
    c.gridx=1; c.gridy=row++; panel.add(txtInicio, c);

    c.gridx=0; c.gridy=row; panel.add(new JLabel("Fin (HH:mm)"), c);
    c.gridx=1; c.gridy=row++; panel.add(txtFin, c);

    c.gridx=0; c.gridy=row; panel.add(new JLabel("Encargado (nombre opcional)"), c);
    c.gridx=1; c.gridy=row++; panel.add(txtEmpleado, c);

    c.gridx=0; c.gridy=row; panel.add(new JLabel("Estado"), c);
    c.gridx=1; c.gridy=row++; panel.add(cmbEstado, c);

    JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    JButton btnOk = new JButton("Guardar");
    JButton btnCancel = new JButton("Cancelar");
    botones.add(btnOk); botones.add(btnCancel);

    JPanel root = new JPanel(new BorderLayout());
    root.add(panel, BorderLayout.CENTER);
    root.add(botones, BorderLayout.SOUTH);
    dlg.setContentPane(root);
    dlg.pack();
    dlg.setLocationRelativeTo(view);

    final TurnoFormData[] result = new TurnoFormData[1];

    btnOk.addActionListener(ev -> {
        LocalDate fecha = parseFecha(txtFecha.getText());
        if (fecha == null) { JOptionPane.showMessageDialog(dlg, "Fecha inválida. Formato: yyyy-MM-dd"); return; }

        String tipo = String.valueOf(cmbTipo.getSelectedItem());
        if (tipo == null || tipo.trim().isEmpty()) { JOptionPane.showMessageDialog(dlg, "El tipo es obligatorio."); return; }

        LocalTime hInicio, hFin;
        try { hInicio = LocalTime.parse(txtInicio.getText().trim(), TF); }
        catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "Inicio inválido. Formato: HH:mm"); return; }
        try { hFin = LocalTime.parse(txtFin.getText().trim(), TF); }
        catch (Exception ex) { JOptionPane.showMessageDialog(dlg, "Fin inválido. Formato: HH:mm"); return; }

        String empleadoNombre = txtEmpleado.getText() == null ? "" : txtEmpleado.getText().trim();
        String estado = String.valueOf(cmbEstado.getSelectedItem());

        // Si está vacío, devolver null para que la capa DAO no escriba encargado_nombre
        String encargadoNombreOrNull = empleadoNombre.isBlank() ? null : empleadoNombre;

        result[0] = new TurnoFormData(fecha, tipo.trim(), encargadoNombreOrNull, estado.trim(), hInicio, hFin);
        dlg.dispose();
    });

    btnCancel.addActionListener(ev -> { result[0] = null; dlg.dispose(); });

    dlg.setVisible(true);
    return result[0];
}
    // Utilidades 

    private LocalDate parseFecha(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDate.parse(s.trim(), DF); }
        catch (DateTimeParseException ex) { return null; }
    }

    private void actualizarEtiquetasPaginacion() {
        view.getLblTotalTurnos().setText(String.valueOf(totalRegistros));
        view.getLblPaginasT().setText(paginaActual + " / " + totalPaginas);
    }

    private void sincronizarSpinnerPagina() {
        int max = Math.max(1, totalPaginas);
        int val = Math.min(Math.max(1, paginaActual), max);
        SpinnerNumberModel m = (SpinnerNumberModel) view.getSpPaginaT().getModel();
        m.setMaximum(max);
        m.setMinimum(1);
        if ((int) m.getNumber() != val) { m.setValue(val); }
    }

    private static Long asLong(Object o) {
        if (o instanceof Long) return (Long) o;
        if (o instanceof Integer) return ((Integer) o).longValue();
        try { return Long.parseLong(String.valueOf(o)); } catch (Exception e) { return null; }
    }
private LocalDateTime buildInicio(LocalDate fecha, java.time.LocalTime hInicio) {
    return LocalDateTime.of(fecha, hInicio);
}
private LocalDateTime buildFin(LocalDate fecha, java.time.LocalTime hInicio, java.time.LocalTime hFin) {
    // Si la hora de fin es "menor" que la de inicio, va al día siguiente (caso Noche)
    LocalDate finDate = hFin.isBefore(hInicio) ? fecha.plusDays(1) : fecha;
    return LocalDateTime.of(finDate, hFin);
}
    // DTO interno
    private static class TurnoFormData {
        final LocalDate fecha;
        final String tipo;
        final String empleadoNombre;
        final String estado;
        final LocalTime inicio;
        final LocalTime fin;
        TurnoFormData(LocalDate fecha, String tipo, String empleadoNombre, String estado,
                      LocalTime inicio, LocalTime fin) {
            this.fecha = fecha;
            this.tipo = tipo;
            this.empleadoNombre = empleadoNombre;
            this.estado = estado;
            this.inicio = inicio;
            this.fin = fin;
        }
    }
}


