package FacultyManagementSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class EvaluationPanel extends JPanel {
    private DefaultTableModel model;
    private JTable table;

    public EvaluationPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel("📋 Teacher Evaluation Records", SwingConstants.CENTER);
        heading.setFont(new Font("SansSerif", Font.BOLD, 22));
        add(heading, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Faculty", "Rating", "Comment", "Submitted At"}, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JTextField nameField = new JTextField(10);
        JTextField deptField = new JTextField(10);
        JButton viewIndBtn = new JButton("View Individual");

        viewIndBtn.addActionListener(e ->
                showIndividual(nameField.getText().trim(), deptField.getText().trim()));

        bottomPanel.add(new JLabel("Faculty Name:"));
        bottomPanel.add(nameField);
        bottomPanel.add(new JLabel("Department:"));
        bottomPanel.add(deptField);
        bottomPanel.add(viewIndBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        loadAllData();
    }

    private void loadAllData() {
        model.setRowCount(0);
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT faculty_name, rating, comment, submitted_at FROM evaluation")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("faculty_name"),
                        rs.getInt("rating") + " ⭐",
                        rs.getString("comment"),
                        rs.getTimestamp("submitted_at")
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Failed to load data: " + ex.getMessage());
        }
    }

    private void showIndividual(String name, String dept) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Individual Evaluation", true);
        dialog.setSize(600, 400);
        dialog.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        DefaultTableModel indModel = new DefaultTableModel(new String[]{"Rating", "Comment", "Submitted At"}, 0);
        JTable indTable = new JTable(indModel);

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT rating, comment, submitted_at FROM evaluation WHERE faculty_name = ? AND department = ?")) {

            stmt.setString(1, name);
            stmt.setString(2, dept);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                indModel.addRow(new Object[]{
                        rs.getInt("rating") + " ⭐",
                        rs.getString("comment"),
                        rs.getTimestamp("submitted_at")
                });
            }

            if (indModel.getRowCount() == 0) {
                JOptionPane.showMessageDialog(this, "No evaluations found for " + name + " in " + dept + " department.");
                return;
            }

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error fetching data: " + ex.getMessage());
        }

        panel.add(new JScrollPane(indTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton exitBtn = new JButton("Exit");
        JButton printBtn = new JButton("Print");

        exitBtn.addActionListener(e -> dialog.dispose());
        printBtn.addActionListener(e -> {
            try {
                indTable.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Unable to print: " + ex.getMessage());
            }
        });

        btnPanel.add(printBtn);
        btnPanel.add(exitBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }


    public JPanel getMainPanel() {
        return this;
    }
}
