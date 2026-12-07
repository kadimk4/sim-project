package view;

import model.SimSale;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class SimShopFrame extends JFrame implements SimShopView {

    private static final String[] TARIFFS = {"Старт", "Оптимум", "Безлим", "Премиум"};
    private static final String[] FILTER_TARIFFS = {"Все", "Старт", "Оптимум", "Безлим", "Премиум"};
    private static final String[] PERIODS = {"День", "Неделя", "Месяц", "Год"};

    private final JTextField fullNameField = new JTextField(16);
    private final JTextField seriesField = new JTextField(6);
    private final JTextField numberField = new JTextField(8);
    private final JTextField codeField = new JTextField(8);
    private final JTextField phoneField = new JTextField(12);
    private final JTextField dateField = new JTextField(10);
    private final JComboBox<String> formTariffBox = new JComboBox<>(TARIFFS);
    private final JButton addButton = new JButton("Оформить");
    private final JLabel errorLabel = new JLabel(" ");

    private final JComboBox<String> filterTariffBox = new JComboBox<>(FILTER_TARIFFS);
    private final JTextField filterNameField = new JTextField(18);

    private final SimShopTableModel tableModel = new SimShopTableModel();
    private final JTable table = new JTable(tableModel);

    private final JComboBox<String> statPeriodBox = new JComboBox<>(PERIODS);
    private final JLabel periodCountLabel = new JLabel("0");

    private final JComboBox<String> statTariffBox = new JComboBox<>(TARIFFS);
    private final JLabel tariffRevenueLabel = new JLabel("0");

    private final DefaultListModel<String> top3Model = new DefaultListModel<>();
    private final JList<String> top3List = new JList<>(top3Model);

    private final JLabel statusLabel = new JLabel("Показано 0 из 0");
    private int currentShown;
    private int currentTotal;
    private int currentRevenue;
    private String currentAverage = "—";
    private int currentUnique;

    private SimShopListener listener;

    public SimShopFrame() {
        setTitle("Салон связи. Оформление SIM-карт");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        buildLayout();
        setSize(980, 680);
        setLocationRelativeTo(null);
    }

    public void setListener(SimShopListener listener) {
        this.listener = listener;
        bindEvents();
    }

    private void buildLayout() {
        setLayout(new BorderLayout(8, 8));

        var formFields = new JPanel(new GridLayout(4, 4, 6, 6));
        formFields.setBorder(BorderFactory.createTitledBorder("Оформление SIM-карты"));
        formFields.add(new JLabel("ФИО:"));
        formFields.add(fullNameField);
        formFields.add(new JLabel("Серия паспорта:"));
        formFields.add(seriesField);
        formFields.add(new JLabel("Номер паспорта:"));
        formFields.add(numberField);
        formFields.add(new JLabel("Код подразделения:"));
        formFields.add(codeField);
        formFields.add(new JLabel("Номер телефона:"));
        formFields.add(phoneField);
        formFields.add(new JLabel("Дата оформления:"));
        formFields.add(dateField);
        formFields.add(new JLabel("Тариф:"));
        formFields.add(formTariffBox);
        formFields.add(new JLabel(""));
        formFields.add(addButton);

        errorLabel.setForeground(Color.RED);
        errorLabel.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));

        var filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Фильтры"));
        filterPanel.add(new JLabel("Тариф:"));
        filterPanel.add(filterTariffBox);
        filterPanel.add(new JLabel("ФИО содержит:"));
        filterPanel.add(filterNameField);

        var topPanel = new JPanel(new BorderLayout(4, 4));
        topPanel.add(formFields, BorderLayout.NORTH);
        topPanel.add(errorLabel, BorderLayout.CENTER);
        topPanel.add(filterPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        var periodCard = new JPanel(new BorderLayout(4, 4));
        periodCard.setBorder(BorderFactory.createTitledBorder("Оформлено за период"));
        periodCard.add(statPeriodBox, BorderLayout.NORTH);
        periodCountLabel.setFont(periodCountLabel.getFont().deriveFont(Font.BOLD, 18f));
        periodCountLabel.setHorizontalAlignment(JLabel.CENTER);
        periodCard.add(periodCountLabel, BorderLayout.CENTER);

        var tariffCard = new JPanel(new BorderLayout(4, 4));
        tariffCard.setBorder(BorderFactory.createTitledBorder("Выручка по тарифу"));
        tariffCard.add(statTariffBox, BorderLayout.NORTH);
        tariffRevenueLabel.setFont(tariffRevenueLabel.getFont().deriveFont(Font.BOLD, 18f));
        tariffRevenueLabel.setHorizontalAlignment(JLabel.CENTER);
        tariffCard.add(tariffRevenueLabel, BorderLayout.CENTER);

        var top3Card = new JPanel(new BorderLayout(4, 4));
        top3Card.setBorder(BorderFactory.createTitledBorder("Топ-3 тарифа"));
        top3List.setVisibleRowCount(3);
        top3Card.add(new JScrollPane(top3List), BorderLayout.CENTER);

        var cardsPanel = new JPanel(new GridLayout(1, 3, 8, 8));
        cardsPanel.add(periodCard);
        cardsPanel.add(tariffCard);
        cardsPanel.add(top3Card);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 6, 8));

        var bottomPanel = new JPanel(new BorderLayout(4, 4));
        bottomPanel.add(cardsPanel, BorderLayout.CENTER);
        bottomPanel.add(statusLabel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void bindEvents() {
        addButton.addActionListener(e -> listener.onAdd());
        filterTariffBox.addActionListener(e -> listener.onFilterChanged());
        statPeriodBox.addActionListener(e -> listener.onPeriodChanged());
        statTariffBox.addActionListener(e -> listener.onStatTariffChanged());

        filterNameField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { listener.onFilterChanged(); }
            @Override public void removeUpdate(DocumentEvent e) { listener.onFilterChanged(); }
            @Override public void changedUpdate(DocumentEvent e) { listener.onFilterChanged(); }
        });
    }

    @Override
    public String[] formValues() {
        return new String[]{
                fullNameField.getText(),
                seriesField.getText(),
                numberField.getText(),
                codeField.getText(),
                phoneField.getText(),
                dateField.getText()
        };
    }

    @Override
    public String formTariff() {
        return (String) formTariffBox.getSelectedItem();
    }

    @Override
    public String filterTariff() {
        return (String) filterTariffBox.getSelectedItem();
    }

    @Override
    public String filterName() {
        return filterNameField.getText();
    }

    @Override
    public String statPeriod() {
        return (String) statPeriodBox.getSelectedItem();
    }

    @Override
    public String statTariff() {
        return (String) statTariffBox.getSelectedItem();
    }

    @Override
    public void showTable(List<SimSale> list) {
        tableModel.setRows(list);
    }

    @Override
    public void showStatus(int shown, int total, int revenue, String average) {
        this.currentShown = shown;
        this.currentTotal = total;
        this.currentRevenue = revenue;
        this.currentAverage = average;
        updateStatusText();
    }

    @Override
    public void showPeriodCount(int n) {
        periodCountLabel.setText(String.valueOf(n));
    }

    @Override
    public void showTariffRevenue(int sum) {
        tariffRevenueLabel.setText(sum + " ₽");
    }

    @Override
    public void showTop3(List<String> lines) {
        top3Model.clear();
        for (var line : lines) {
            top3Model.addElement(line);
        }
    }

    @Override
    public void showUnique(int n) {
        this.currentUnique = n;
        updateStatusText();
    }

    private void updateStatusText() {
        statusLabel.setText("Показано " + currentShown + " из " + currentTotal
                + " | Выручка: " + currentRevenue
                + " | Средний чек: " + currentAverage
                + " | Уникальных клиентов: " + currentUnique);
    }

    @Override
    public void showError(String message) {
        errorLabel.setText(message);
    }

    @Override
    public void clearError() {
        errorLabel.setText(" ");
    }

    @Override
    public void clearForm() {
        fullNameField.setText("");
        seriesField.setText("");
        numberField.setText("");
        codeField.setText("");
        phoneField.setText("");
        dateField.setText("");
    }
}
