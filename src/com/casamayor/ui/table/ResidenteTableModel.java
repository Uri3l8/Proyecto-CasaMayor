/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.casamayor.ui.table;

/**
 *
 * @author Capito
 */
import com.casamayor.model.Residente;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/** Modelo de tabla para listar residentes. */
public class ResidenteTableModel extends AbstractTableModel {

    private final String[] cols = {
        "ID", "Nombres", "Apellidos", "Edad", "Sexo", "Habitación", "Cama", "Estado"
    };
    private final List<Residente> data = new ArrayList<>();

    /** Reemplaza el contenido de la tabla. */
    public void setData(List<Residente> items) {
        data.clear();
        if (items != null) data.addAll(items);
        fireTableDataChanged();
    }

    /** Devuelve el objeto en la fila indicada. */
    public Residente getAt(int rowIndex) {
        return data.get(rowIndex);
    }

    @Override public int getRowCount() { return data.size(); }
    @Override public int getColumnCount() { return cols.length; }
    @Override public String getColumnName(int column) { return cols[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Residente r = data.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> r.getId();
            case 1 -> r.getNombres();
            case 2 -> r.getApellidos();
            case 3 -> r.getEdad(); // calculada desde fechaNacimiento
            case 4 -> r.getSexo() == null ? "" : r.getSexo().name();
            case 5 -> r.getHabitacion();
            case 6 -> r.getCama();
            case 7 -> r.getEstado() == null ? "" : r.getEstado().name();
            default -> "";
        };
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return switch (columnIndex) {
            case 0 -> Long.class;
            case 3 -> Integer.class;
            default -> String.class;
        };
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false; // la edición se maneja con el formulario lateral
    }
}
