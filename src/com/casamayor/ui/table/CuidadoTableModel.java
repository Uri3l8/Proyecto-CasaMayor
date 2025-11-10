/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.ui.table;

/**
 *
 * @author Capito
 */
import com.casamayor.model.Cuidado;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Modelo de tabla para listar cuidados. */
public class CuidadoTableModel extends AbstractTableModel {

    private final String[] cols = { "ID", "Fecha/Hora", "Tipo", "Detalle", "Responsable", "Residente" };
    private final List<Cuidado> data = new ArrayList<>();
    private final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public void setData(List<Cuidado> items) {
        data.clear();
        if (items != null) data.addAll(items);
        fireTableDataChanged();
    }

    public Cuidado getAt(int row) { return data.get(row); }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int c) { return cols[c]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Cuidado c = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> c.getId();
            case 1 -> c.getFechaHora() == null ? "" : c.getFechaHora().format(F);
            case 2 -> c.getTipo() == null ? "" : c.getTipo().name();
            case 3 -> c.getDetalle();
            case 4 -> c.getResponsable();
            case 5 -> c.getResidenteId(); // si luego quieres nombre, haremos JOIN
            default -> "";
        };
    }

    @Override public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0 -> Long.class;
            default -> String.class;
        };
    }

    @Override public boolean isCellEditable(int rowIndex, int columnIndex) { return false; }
}
