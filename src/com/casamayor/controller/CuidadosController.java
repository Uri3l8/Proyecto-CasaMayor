/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.casamayor.controller;

import com.casamayor.model.Cuidado;
import com.casamayor.model.Residente;
import com.casamayor.model.TipoCuidado;
import com.casamayor.service.CuidadosService;
import com.casamayor.service.ResidenteService;
import com.casamayor.ui.CasaMayorApp;

import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.NumberFormatter;
import java.awt.*;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.List;

public class CuidadosController {

    private final CasaMayorApp view;
    private final CuidadosService service = new CuidadosService();
    private final ResidenteService residenteService = new ResidenteService();

    private final DateTimeFormatter F   = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter FDT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Long editId = null;
    private int page = 1;
    private final int pageSize = 20;

    private final Map<Long,String> residentNameCache = new HashMap<>();

    public CuidadosController(CasaMayorApp view) { this.view = view; }

    public void init() {
        cargarResidentesEnCombo(view.getCmbResidenteC());

        JComboBox<String> cmbTipo = view.getCmbTipoCuidado();
        if (cmbTipo.getItemCount() == 0 || !"Todos".equalsIgnoreCase(String.valueOf(cmbTipo.getItemAt(0)))) {
            cmbTipo.insertItemAt("Todos", 0);
        }
        cmbTipo.setSelectedIndex(0);

        view.getTblCuidados().getSelectionModel().addListSelectionListener((ListSelectionEvent e) -> {
            if (!e.getValueIsAdjusting()) {
                int viewRow = view.getTblCuidados().getSelectedRow();
                if (viewRow >= 0) {
                    int modelRow = (view.getTblCuidados().getRowSorter() != null)
                            ? view.getTblCuidados().convertRowIndexToModel(viewRow)
                            : viewRow;

                    int cId = findCol(view.getTblCuidados(), "ID");
                    if (cId >= 0) {
                        Object val = view.getTblCuidados().getModel().getValueAt(modelRow, cId);
                        editId = (val == null) ? null : Long.valueOf(val.toString());
                    } else {
                        editId = null;
                    }
                    llenarFormularioDesdeFilaModel(modelRow);
                }
            }
        });

        view.getBtnBuscarCuidados().addActionListener(e -> { page = 1; view.getSpPaginaC().setValue(page); cargarTabla(); });
        view.getBtnAnteriorC().addActionListener(e -> { if (page > 1) { page--; view.getSpPaginaC().setValue(page); cargarTabla(); }});
        view.getBtnSiguienteC().addActionListener(e -> { page++; view.getSpPaginaC().setValue(page); cargarTabla(); });

        view.getSpPaginaC().addChangeListener(e -> {
            try {
                int p = Integer.parseInt(String.valueOf(view.getSpPaginaC().getValue()));
                if (p < 1) p = 1;
                page = p;
                cargarTabla();
            } catch (NumberFormatException ignore) {}
        });

        view.getBtnNuevoCuidado().addActionListener(e -> {
            Cuidado c = mostrarDialogoNuevo();
            if (c == null) return;
            try {
                long id = service.crear(c);
                info("Creado con ID: " + id);
                cargarTabla();
            } catch (Exception ex) {
                error("Error al guardar: " + ex.getMessage());
            }
        });

        view.getBtnEditarCuidado().addActionListener(e -> {
            int viewRow = view.getTblCuidados().getSelectedRow();
            if (viewRow < 0) { info("Selecciona un registro para editar"); return; }
            int modelRow = (view.getTblCuidados().getRowSorter() != null)
                    ? view.getTblCuidados().convertRowIndexToModel(viewRow)
                    : viewRow;

            int cId = findCol(view.getTblCuidados(), "ID");
            if (cId < 0) { info("No existe la columna ID en la tabla"); return; }
            Object val = view.getTblCuidados().getModel().getValueAt(modelRow, cId);
            if (val == null) { info("ID no encontrado"); return; }
            Long id = Long.valueOf(val.toString());

            Cuidado editado = mostrarDialogoEditar(modelRow);
            if (editado == null) return;
            editado.setId(id);

            try {
                service.actualizar(editado);
                info("Registro actualizado");
                cargarTabla();
            } catch (Exception ex) {
                error("Error al actualizar: " + ex.getMessage());
            }
        });

        view.getBtnEliminarCuidado().addActionListener(e -> {
            int viewRow = view.getTblCuidados().getSelectedRow();
            if (viewRow < 0) { info("Selecciona un registro para eliminar"); return; }
            int modelRow = (view.getTblCuidados().getRowSorter() != null)
                    ? view.getTblCuidados().convertRowIndexToModel(viewRow)
                    : viewRow;

            int cId = findCol(view.getTblCuidados(), "ID");
            if (cId < 0) { info("No existe la columna ID en la tabla"); return; }
            Object val = view.getTblCuidados().getModel().getValueAt(modelRow, cId);
            if (val == null) { info("ID no encontrado"); return; }

            int opt = JOptionPane.showConfirmDialog(view, "¿Eliminar el cuidado seleccionado?", "Confirmar", JOptionPane.YES_NO_OPTION);
            if (opt == JOptionPane.YES_OPTION) {
                try {
                    service.eliminar(Long.parseLong(val.toString()));
                    cargarTabla();
                    editId = null;
                } catch (Exception ex) {
                    error("Error al eliminar: " + ex.getMessage());
                }
            }
        });

        if (view.getSpPaginaC().getModel().getValue() == null) view.getSpPaginaC().setValue(1);
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            long residenteId = obtenerResidenteIdDesdeCombo(view.getCmbResidenteC());
            TipoCuidado tipo = parseTipoCuidado(comboText(view.getCmbTipoCuidado()));
            LocalDate desde = parseFecha(view.getTxtDesdeC().getText());
            LocalDate hasta = parseFecha(view.getTxtHastaC().getText());

            List<Cuidado> all = service.listar(desde, hasta, tipo, residenteId);

            int total = all.size();
            int totalPages = Math.max(1, (int) Math.ceil(total / (double) pageSize));
            if (page > totalPages) page = totalPages;
            if (page < 1) page = 1;
            int from = Math.max(0, (page - 1) * pageSize);
            int to = Math.min(total, from + pageSize);

            asegurarModeloTabla();
            actualizarTabla(all.subList(from, to));

            view.getLblTotalCuidados().setText("Total: " + total);
            view.getLblPaginasC().setText(String.valueOf(totalPages));
            view.getBtnAnteriorC().setEnabled(page > 1);
            view.getBtnSiguienteC().setEnabled(page < totalPages);
        } catch (Exception ex) {
            error("Error al cargar: " + ex.getMessage());
        }
    }

    private void asegurarModeloTabla() {
        if (!(view.getTblCuidados().getModel() instanceof DefaultTableModel)) {
            view.getTblCuidados().setModel(new DefaultTableModel(
                    new Object[]{"ID", "Fecha/Hora", "Tipo", "Detalle", "Responsable", "Residente"}, 0
            ) { @Override public boolean isCellEditable(int r, int c) { return false; } });
            return;
        }
        DefaultTableModel m = (DefaultTableModel) view.getTblCuidados().getModel();
        if (m.getColumnCount() < 6) {
            view.getTblCuidados().setModel(new DefaultTableModel(
                    new Object[]{"ID", "Fecha/Hora", "Tipo", "Detalle", "Responsable", "Residente"}, 0
            ) { @Override public boolean isCellEditable(int r, int c) { return false; } });
        }
    }

    private void actualizarTabla(List<Cuidado> items) {
        DefaultTableModel m = (DefaultTableModel) view.getTblCuidados().getModel();
        m.setRowCount(0);

        for (Cuidado c : items) {
            Long resp = null;
            try { resp = (Long) Cuidado.class.getMethod("getResponsableId").invoke(c); } catch (Exception ignored) {}

            String residenteNombre = nombreResidente(c.getResidenteId());
            m.addRow(new Object[]{
                    c.getId(),
                    c.getFechaHora() == null ? "" : c.getFechaHora().format(FDT),
                    c.getTipo() == null ? "" : c.getTipo().name(),
                    c.getDetalle() == null ? "" : c.getDetalle(),
                    resp == null ? "" : String.valueOf(resp),
                    residenteNombre
            });
        }
    }

    private void llenarFormularioDesdeFilaModel(int modelRow) {
        JTable t = view.getTblCuidados();
        int cTip = findCol(t, "Tipo");
        int cRes = findCol(t, "Residente");
        if (cTip >= 0) {
            Object v = t.getModel().getValueAt(modelRow, cTip);
            selectCombo(view.getCmbTipoCuidado(), v == null ? "" : v.toString());
        }
        if (cRes >= 0) {
            Object v = t.getModel().getValueAt(modelRow, cRes);
            selectCombo(view.getCmbResidenteC(), v == null ? "" : v.toString());
        }
    }

    private Cuidado mostrarDialogoNuevo() { return dialogoCuidado(null, null, null, null, null); }

    private Cuidado mostrarDialogoEditar(int modelRow) {
        JTable t = view.getTblCuidados();
        int cFecha = findCol(t, "Fecha/Hora");
        int cTipo  = findCol(t, "Tipo");
        int cDet   = findCol(t, "Detalle");
        int cResp  = findCol(t, "Responsable");
        int cRes   = findCol(t, "Residente");

        String fecha = (cFecha >= 0) ? nvl(t.getModel().getValueAt(modelRow, cFecha)) : "";
        String tipo  = (cTipo  >= 0) ? nvl(t.getModel().getValueAt(modelRow, cTipo))  : "";
        String det   = (cDet   >= 0) ? nvl(t.getModel().getValueAt(modelRow, cDet))   : "";
        String resp  = (cResp  >= 0) ? nvl(t.getModel().getValueAt(modelRow, cResp))  : "";
        String resNom= (cRes   >= 0) ? nvl(t.getModel().getValueAt(modelRow, cRes))   : "";

        return dialogoCuidado(fecha, tipo, det, resp, resNom);
    }

    private Cuidado dialogoCuidado(String fechaInit, String tipoInit, String detalleInit, String respInit, String residenteNombreInit) {
        JDialog dlg = new JDialog(view, (fechaInit == null ? "Nuevo Cuidado" : "Editar Cuidado"), true);
        dlg.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        dlg.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6,8,6,8);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;

        JLabel lbFecha = new JLabel("Fecha/Hora (yyyy-MM-dd HH:mm):");
        JTextField txFecha = new JTextField( (fechaInit == null || fechaInit.isBlank())
                ? LocalDateTime.now().format(FDT) : fechaInit, 18);

        JLabel lbTipo  = new JLabel("Tipo de cuidado:");
        JComboBox<String> cbTipo = new JComboBox<>();
        for (TipoCuidado t : TipoCuidado.values()) cbTipo.addItem(t.name());
        if (tipoInit != null) selectItem(cbTipo, tipoInit);
        else selectItem(cbTipo, comboText(view.getCmbTipoCuidado()));

        JLabel lbRes = new JLabel("Residente:");
        JComboBox<String> cbRes = new JComboBox<>();
        cargarResidentesEnCombo(cbRes);
        if (residenteNombreInit != null && !residenteNombreInit.isBlank()) {
            selectItemContains(cbRes, residenteNombreInit.trim());
        } else {
            selectItem(cbRes, String.valueOf(view.getCmbResidenteC().getSelectedItem()));
        }

        JLabel lbDet = new JLabel("Detalle:");
        JTextArea taDetalle = new JTextArea(4, 28);
        taDetalle.setText(detalleInit == null ? "" : detalleInit);
        JScrollPane spDet = new JScrollPane(taDetalle);

        JLabel lbResp = new JLabel("Responsable ID (opcional):");
        NumberFormatter nf = new NumberFormatter(NumberFormat.getIntegerInstance());
        nf.setValueClass(Long.class);
        nf.setAllowsInvalid(false);
        nf.setMinimum(0L);
        JFormattedTextField tfResp = new JFormattedTextField(nf);
        tfResp.setColumns(8);
        if (respInit != null && !respInit.isBlank()) {
            try { tfResp.setValue(Long.parseLong(respInit.trim())); } catch (NumberFormatException ignore) {}
        }

        JButton btnOk = new JButton("Aceptar");
        JButton btnCancel = new JButton("Cancelar");

        int r = 0;
        gc.gridx=0; gc.gridy=r; gc.weightx=0; dlg.add(lbFecha, gc);
        gc.gridx=1; gc.gridy=r++; gc.weightx=1; dlg.add(txFecha, gc);

        gc.gridx=0; gc.gridy=r; gc.weightx=0; dlg.add(lbTipo, gc);
        gc.gridx=1; gc.gridy=r++; gc.weightx=1; dlg.add(cbTipo, gc);

        gc.gridx=0; gc.gridy=r; gc.weightx=0; dlg.add(lbRes, gc);
        gc.gridx=1; gc.gridy=r++; gc.weightx=1; dlg.add(cbRes, gc);

        gc.gridx=0; gc.gridy=r; gc.weightx=0; dlg.add(lbDet, gc);
        gc.gridx=1; gc.gridy=r++; gc.weightx=1; dlg.add(spDet, gc);

        gc.gridx=0; gc.gridy=r; gc.weightx=0; dlg.add(lbResp, gc);
        gc.gridx=1; gc.gridy=r++; gc.weightx=1; dlg.add(tfResp, gc);

        JPanel pnlBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlBtns.add(btnOk); pnlBtns.add(btnCancel);
        gc.gridx=0; gc.gridy=r; gc.gridwidth=2; gc.weightx=1; dlg.add(pnlBtns, gc);

        final Cuidado[] result = new Cuidado[1];

        btnOk.addActionListener(ev -> {
            LocalDateTime fh = parseFechaHora(txFecha.getText());
            if (fh == null) { error("Fecha/Hora inválida. Formato: yyyy-MM-dd HH:mm"); return; }

            String tipoSel = String.valueOf(cbTipo.getSelectedItem());
            TipoCuidado tipo = parseTipoCuidado(tipoSel);

            long resId = obtenerResidenteIdDesdeCombo(cbRes);
            if (resId <= 0) { error("Selecciona un residente válido."); return; }

            Cuidado c = new Cuidado();
            c.setFechaHora(fh);
            c.setTipo(tipo);
            c.setDetalle(taDetalle.getText() == null ? "" : taDetalle.getText().trim());
            c.setResidenteId(resId);
            try {
                if (tfResp.getValue() != null) {
                    Long rid = ((Number) tfResp.getValue()).longValue();
                    Cuidado.class.getMethod("setResponsableId", Long.class).invoke(c, rid);
                }
            } catch (Exception ignore) { }

            result[0] = c;
            dlg.dispose();
        });
        btnCancel.addActionListener(ev -> { result[0] = null; dlg.dispose(); });

        dlg.pack();
        dlg.setLocationRelativeTo(view);
        dlg.setVisible(true);
        return result[0];
    }

    private void cargarResidentesEnCombo(JComboBox<String> combo) {
        combo.removeAllItems();
        combo.addItem("Todos");
        residentNameCache.clear();
        try {
            List<Residente> list = residenteService.listar("", "Nombre", true);
            for (Residente r : list) {
                String nombre = (r.getNombres() == null ? "" : r.getNombres()) +
                        " " +
                        (r.getApellidos() == null ? "" : r.getApellidos());
                residentNameCache.put(r.getId(), nombre.trim());
                combo.addItem(r.getId() + " - " + nombre.trim());
            }
        } catch (Exception ex) {
        }
        combo.setSelectedIndex(0);
    }

    private String nombreResidente(Long id) {
        if (id == null || id <= 0) return "";
        String n = residentNameCache.get(id);
        if (n != null) return n;
        try {
            Residente r = residenteService.obtener(id);
            if (r != null) {
                n = ((r.getNombres()==null?"":r.getNombres()) + " " + (r.getApellidos()==null?"":r.getApellidos())).trim();
                residentNameCache.put(id, n);
                return n;
            }
        } catch (Exception ignore) {}
        return String.valueOf(id);
    }

    private int findCol(JTable t, String name) {
        for (int i = 0; i < t.getColumnCount(); i++) {
            String n = t.getColumnName(i);
            if (n != null && n.trim().equalsIgnoreCase(name)) return i;
        }
        return -1;
    }

    private void selectCombo(JComboBox<String> combo, String texto) {
        if (texto == null) return;
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (texto.equalsIgnoreCase(String.valueOf(combo.getItemAt(i)))) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }
    private void selectItem(JComboBox<?> combo, String texto) {
        if (texto == null) return;
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (texto.equalsIgnoreCase(String.valueOf(combo.getItemAt(i)))) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }
    private void selectItemContains(JComboBox<?> combo, String contains) {
        if (contains == null) return;
        for (int i = 0; i < combo.getItemCount(); i++) {
            String it = String.valueOf(combo.getItemAt(i));
            if (it.toLowerCase().contains(contains.toLowerCase())) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }

    private String comboText(JComboBox<String> combo) {
        Object v = combo.getSelectedItem();
        return v == null ? "" : v.toString().trim();
    }

    private LocalDate parseFecha(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDate.parse(s.trim(), F); }
        catch (DateTimeParseException ex) { return null; }
    }
    private LocalDateTime parseFechaHora(String s) {
        if (s == null || s.isBlank()) return null;
        try { return LocalDateTime.parse(s.trim(), FDT); }
        catch (DateTimeParseException ex) { return null; }
    }

    private long obtenerResidenteIdDesdeCombo(JComboBox<?> combo) {
        String s = String.valueOf(combo.getSelectedItem());
        if (s == null || s.isBlank()) return 0L;
        int i = 0;
        while (i < s.length() && Character.isDigit(s.charAt(i))) i++;
        if (i == 0) return 0L;
        try { return Long.parseLong(s.substring(0, i)); } catch (NumberFormatException ex) { return 0L; }
    }

    private TipoCuidado parseTipoCuidado(String s) {
        if (s == null || s.isBlank()) return null;
        String t = s.trim().replace(' ', '_').toUpperCase();
        try { return TipoCuidado.valueOf(t); } catch (IllegalArgumentException ex) { return null; }
    }

    private String nvl(Object x) { return x == null ? "" : String.valueOf(x); }
    private void info(String s) { JOptionPane.showMessageDialog(view, s, "Info", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String s) { JOptionPane.showMessageDialog(view, s, "Error", JOptionPane.ERROR_MESSAGE); }
}





