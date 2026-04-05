package FacultyManagementSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

public class SalaryPanel {
    private JPanel mainPanel;
    private JTextField facultyIdField, amountField;
    private JComboBox<String> monthCombo;
    private JSpinner yearSpinner;
    private JTable salaryTable;
    private DefaultTableModel tableModel;
    private JScrollPane tableScrollPane;
    private JPanel tablePanel;

    public SalaryPanel() {
        mainPanel = new JPanel(new BorderLayout());

        // 🔷 Input Panel
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        inputPanel.add(new JLabel("Faculty ID:"), gbc);
        gbc.gridx = 1;
        facultyIdField = new JTextField(10);
        inputPanel.add(facultyIdField, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Month:"), gbc);
        gbc.gridx = 3;
        String[] months = {"January", "February", "March", "April", "May", "June", "July",
                "August", "September", "October", "November", "December"};
        monthCombo = new JComboBox<>(months);
        inputPanel.add(monthCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        inputPanel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        SpinnerModel yearModel = new SpinnerNumberModel(2025, 2000, 2100, 1);
        yearSpinner = new JSpinner(yearModel);
        inputPanel.add(yearSpinner, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Amount:"), gbc);
        gbc.gridx = 3;
        amountField = new JTextField(10);
        inputPanel.add(amountField, gbc);

        // 🔷 Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton addBtn = new JButton("Add Salary");
        JButton viewBtn = new JButton("View All");
        JButton viewIndBtn = new JButton("View Individual");
        JButton printBtn = new JButton("Print");
        buttonPanel.add(addBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(viewIndBtn);
        buttonPanel.add(printBtn);

        // Top Panel
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(inputPanel);
        topPanel.add(buttonPanel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // 🔷 JTable + ScrollPane
        String[] columnNames = {"Faculty ID", "Name", "Department", "Month", "Amount"};
        tableModel = new DefaultTableModel(columnNames, 0);
        salaryTable = new JTable(tableModel);
        tableScrollPane = new JScrollPane(salaryTable);

        tablePanel = new JPanel(new BorderLayout());
        tablePanel.add(tableScrollPane, BorderLayout.CENTER);
        tablePanel.setVisible(false);
        mainPanel.add(tablePanel, BorderLayout.CENTER);

        // Action Listeners
        addBtn.addActionListener(e -> addSalary());
        viewBtn.addActionListener(e -> viewSalaries());
        viewIndBtn.addActionListener(e -> viewIndividualSalary());
        printBtn.addActionListener(e -> {
            try {
                salaryTable.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(mainPanel, "Print failed.");
            }
        });
    }

    private void addSalary() {
        try {
            int facultyId = Integer.parseInt(facultyIdField.getText().trim());
            String month = monthCombo.getSelectedItem().toString();
            int year = (int) yearSpinner.getValue();
            double amount = Double.parseDouble(amountField.getText().trim());

            String fullMonth = month + " " + year;
            Salary salary = new Salary(facultyId, fullMonth, amount);

            if (SalaryService.addSalary(salary)) {
                JOptionPane.showMessageDialog(mainPanel, "Salary added!");
                facultyIdField.setText("");
                amountField.setText("");
            } else {
                JOptionPane.showMessageDialog(mainPanel, "Failed to add.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainPanel, "Invalid input.");
        }
    }

    private void viewSalaries() {
        tableModel.setRowCount(0);
        ArrayList<Salary> list = SalaryService.getAllSalaries();
        for (Salary s : list) {
            String[] nameDept = getFacultyNameAndDeptById(s.getFacultyId());
            tableModel.addRow(new Object[]{
                    s.getFacultyId(),
                    nameDept[0],
                    nameDept[1],
                    s.getMonth(),
                    s.getAmount()
            });
        }
        toggleTableVisibility();
    }

    private void viewIndividualSalary() {
        String input = JOptionPane.showInputDialog(mainPanel, "Enter Faculty ID:");
        if (input != null && !input.trim().isEmpty()) {
            try {
                int facultyId = Integer.parseInt(input.trim());
                tableModel.setRowCount(0);
                ArrayList<Salary> list = SalaryService.getAllSalaries();
                for (Salary s : list) {
                    if (s.getFacultyId() == facultyId) {
                        String[] nameDept = getFacultyNameAndDeptById(facultyId);
                        tableModel.addRow(new Object[]{
                                s.getFacultyId(),
                                nameDept[0],
                                nameDept[1],
                                s.getMonth(),
                                s.getAmount()
                        });
                    }
                }
                toggleTableVisibility();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(mainPanel, "Invalid Faculty ID.");
            }
        }
    }

    private void toggleTableVisibility() {
        boolean hasData = tableModel.getRowCount() > 0;
        tablePanel.setVisible(hasData);
        tablePanel.revalidate();
        tablePanel.repaint();
    }

    private String[] getFacultyNameAndDeptById(int facultyId) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            PreparedStatement stmt = conn.prepareStatement("SELECT name, department FROM faculty WHERE id = ?");
            stmt.setInt(1, facultyId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new String[]{rs.getString("name"), rs.getString("department")};
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new String[]{"Unknown", "Unknown"};
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}
