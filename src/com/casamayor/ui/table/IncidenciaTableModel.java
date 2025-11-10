/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.ui.table;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

/**
 * @author Capito
 * TableModel para Incidencias: {ID, Severidad, Estado, Fecha, Descripción}. 
 */
public class IncidenciaTableModel extends AbstractTableModel {
    private final String[] cols = {"ID", "Fecha/Hora", "Tipo", "Severidad", "Descripción", "Residente", "Estado"};
    private final Class<?>[] types = {Long.class, String.class, String.class, String.class, String.class, String.class, String.class};
    private final List<Object[]> rows = new ArrayList<>();

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int column) { return cols[column]; }
    @Override public Class<?> getColumnClass(int columnIndex) { return types[columnIndex]; }
    @Override public boolean isCellEditable(int r, int c) { return false; }
    @Override public Object getValueAt(int rowIndex, int columnIndex) { return rows.get(rowIndex)[columnIndex]; }

    public void setRows(List<Object[]> data) { rows.clear(); if (data != null) rows.addAll(data); fireTableDataChanged(); }
    public Object[] getRow(int idx) { return rows.get(idx); }
    public void clear() { rows.clear(); fireTableDataChanged(); }
}
