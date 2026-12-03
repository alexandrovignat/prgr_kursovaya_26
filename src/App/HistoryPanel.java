package App;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class HistoryPanel extends JPanel {

    private JTable table;
    private DefaultTableModel tableModel;
    private TableRowSorter<DefaultTableModel> sorter;

    public HistoryPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // 1. Верхняя панель: Поиск и кнопки
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JLabel searchLabel = new JLabel("Поиск:");
        JTextField searchField = new JTextField(15);

        JButton deleteButton = new JButton("Удалить выбранное");
        JButton refreshButton = new JButton("Обновить");

        topPanel.add(searchLabel);
        topPanel.add(searchField);
        topPanel.add(refreshButton);
        topPanel.add(deleteButton);

        add(topPanel, BorderLayout.NORTH);

        // 2. Таблица
        String[] columns = {"ID", "Тип расчета", "Входные данные", "Результат", "Дата"};

        // Делаем ячейки нередактируемыми (чтобы нельзя было кликнуть и стереть текст)
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);

        // Создаем сортировщик (позволяет кликать по заголовкам для сортировки)
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // 3. Логика кнопки "Обновить" (загружает данные из БД)
        refreshButton.addActionListener(e -> loadData());

        // 4. Логика поиска (фильтрация)
        searchField.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent e) {
                String text = searchField.getText();
                if (text.trim().length() == 0) {
                    sorter.setRowFilter(null); // Если пусто - показываем всё
                } else {
                    // Фильтруем по всем колонкам
                    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        // 5. Логика кнопки "Удалить"
        deleteButton.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Выберите строку для удаления!");
                return;
            }

            // Берем ID из первой колонки (индекс 0)
            int id = (int) table.getValueAt(selectedRow, 0);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Вы уверены, что хотите удалить запись ID " + id + "?",
                    "Подтверждение", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                DBManager.deleteCalculation(id);
                loadData(); // Обновляем таблицу после удаления
            }
        });

        // Загружаем данные при создании панели
        loadData();
    }

    // Метод для загрузки данных из БД в таблицу
    private void loadData() {
        tableModel.setRowCount(0); // Очищаем таблицу
        List<Object[]> data = DBManager.getAllCalculations();
        for (Object[] row : data) {
            tableModel.addRow(row);
        }
    }
}