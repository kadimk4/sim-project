package view;

import model.SimSale;

import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class SimShopTableModel extends AbstractTableModel {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String[] COLUMNS = {"№", "Дата", "ФИО", "Телефон", "Тариф", "Цена", "Паспорт"};
    private List<SimSale> rows = new ArrayList<>();

    public void setRows(List<SimSale> rows) {
        this.rows = rows == null ? List.of() : List.copyOf(rows);
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return rows.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return false;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        var sale = rows.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> rowIndex + 1;
            case 1 -> sale.date().format(DATE_FORMATTER);
            case 2 -> sale.fullName();
            case 3 -> sale.phone();
            case 4 -> sale.tariff();
            case 5 -> sale.price();
            case 6 -> sale.passportSeries() + " " + sale.passportNumber();
            default -> "";
        };
    }
}
