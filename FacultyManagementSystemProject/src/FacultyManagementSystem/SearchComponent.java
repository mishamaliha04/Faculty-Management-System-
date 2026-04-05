package FacultyManagementSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class SearchComponent {
    private JPanel mainPanel;
    private JComboBox<String> searchTypeBox;
    private JTextField searchField;
    private JTable resultTable;
    private DefaultTableModel tableModel;

    public SearchComponent() {
        mainPanel = new JPanel(new BorderLayout());

        // === TOP SEARCH BAR PANEL ===
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        JLabel typeLabel = new JLabel("Search Type:");
        searchTypeBox = new JComboBox<>(new String[]{"Faculty", "Department"});

        JLabel keywordLabel = new JLabel("Keyword:");
        searchField = new JTextField(20);

        JButton searchBtn = new JButton("Search");

        topPanel.add(typeLabel);
        topPanel.add(searchTypeBox);
        topPanel.add(keywordLabel);
        topPanel.add(searchField);
        topPanel.add(searchBtn);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // === CENTER TABLE ===
        tableModel = new DefaultTableModel();
        resultTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(resultTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // === Action Listener ===
        searchBtn.addActionListener(e -> performSearch());
    }

    private void performSearch() {
        String type = searchTypeBox.getSelectedItem().toString();
        String keyword = searchField.getText().trim();

        switch (type) {
            case "Faculty" -> searchFaculty(keyword);
            case "Department" -> searchDepartment(keyword);
        }
    }

    private void searchFaculty(String keyword) {
        tableModel.setColumnIdentifiers(new String[]{"ID", "Name", "Department", "Email", "Phone"});
        tableModel.setRowCount(0);
        ArrayList<Faculty> list = FacultyService.getAllFaculty();
        for (Faculty f : list) {
            if (String.valueOf(f.getId()).contains(keyword) ||
                    f.getName().toLowerCase().contains(keyword.toLowerCase())) {
                tableModel.addRow(new Object[]{
                        f.getId(), f.getName(), f.getDepartment(), f.getEmail(), f.getPhone()
                });
            }
        }
    }

    private void searchDepartment(String keyword) {
        tableModel.setColumnIdentifiers(new String[]{"ID", "Name", "Department", "Email", "Phone"});
        tableModel.setRowCount(0);
        ArrayList<Faculty> list = FacultyService.getAllFaculty();
        for (Faculty f : list) {
            if (f.getDepartment().toLowerCase().contains(keyword.toLowerCase())) {
                tableModel.addRow(new Object[]{
                        f.getId(), f.getName(), f.getDepartment(), f.getEmail(), f.getPhone()
                });
            }
        }
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
