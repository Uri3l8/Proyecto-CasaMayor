/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.ui.table;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Gerson
 * TableModel para Turnos:
 * {ID, Fecha, Inicio, Fin, Tipo, Encargado, Estado}.
 * Compatible con TurnosController.
 */
public class TurnoTableModel extends AbstractTableModel {

    private final String[] cols = {"ID", "Fecha", "Inicio", "Fin", "Tipo", "Encargado", "Estado"};
    private final Class<?>[] types = {
        Long.class, String.class, String.class, String.class, String.class, String.class, String.class
    };
    private final List<Object[]> rows = new ArrayList<>();

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int column) { return cols[column]; }
    @Override public Class<?> getColumnClass(int columnIndex) { return types[columnIndex]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (rowIndex < 0 || rowIndex >= rows.size()) return null;
        Object[] fila = rows.get(rowIndex);
        if (fila == null || columnIndex >= fila.length) return null;
        return fila[columnIndex];
    }

    /** Carga nuevas filas en el modelo. */
    public void setRows(List<Object[]> data) {
        rows.clear();
        if (data != null) rows.addAll(data);
        fireTableDataChanged();
    }

    /** Devuelve una fila específica. */
    public Object[] getRow(int idx) {
        if (idx < 0 || idx >= rows.size()) return null;
        return rows.get(idx);
    }

    /** Limpia el modelo. */
    public void clear() {
        rows.clear();
        fireTableDataChanged();
    }
}
