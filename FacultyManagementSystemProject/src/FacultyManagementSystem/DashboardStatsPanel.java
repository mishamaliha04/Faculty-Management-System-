package FacultyManagementSystem;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DashboardStatsPanel extends JPanel {
    private JLabel totalFacultyLabel;
    private JLabel totalDepartmentsLabel;
    private JLabel totalAttendanceLabel;
    private JLabel totalSalaryLabel;

    public DashboardStatsPanel() {
        setLayout(new GridLayout(2, 2, 20, 20));
        setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        setBackground(Color.WHITE);

        totalFacultyLabel = createStatLabel("Total Faculty Members", "0");
        totalDepartmentsLabel = createStatLabel("Total Departments", "0");
        totalAttendanceLabel = createStatLabel("Attendance This Month", "0");
        totalSalaryLabel = createStatLabel("Salary Paid This Month", "0 BDT");

        add(totalFacultyLabel);
        add(totalDepartmentsLabel);
        add(totalAttendanceLabel);
        add(totalSalaryLabel);

        loadStatsFromDatabase();
    }

    private JLabel createStatLabel(String title, String value) {
        JLabel label = new JLabel("<html><center><h2>" + title + "</h2><br/><h1>" + value + "</h1></center></html>", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(240, 240, 250));
        label.setBorder(BorderFactory.createLineBorder(new Color(150, 150, 200), 1));
        return label;
    }

    private void loadStatsFromDatabase() {
        try (Connection conn = DatabaseConnection.getConnection()) {

            // Total Faculty
            ResultSet rs1 = conn.prepareStatement("SELECT COUNT(*) FROM faculty").executeQuery();
            if (rs1.next()) {
                totalFacultyLabel.setText(formatLabel("Total Faculty Members", rs1.getString(1)));
            }

            // Total Departments
            ResultSet rs2 = conn.prepareStatement("SELECT COUNT(DISTINCT department) FROM faculty").executeQuery();
            if (rs2.next()) {
                totalDepartmentsLabel.setText(formatLabel("Total Departments", rs2.getString(1)));
            }

            // Attendance This Month
            ResultSet rs3 = conn.prepareStatement("SELECT COUNT(*) FROM attendance WHERE MONTH(date) = MONTH(CURDATE()) AND YEAR(date) = YEAR(CURDATE())").executeQuery();
            if (rs3.next()) {
                totalAttendanceLabel.setText(formatLabel("Attendance This Month", rs3.getString(1)));
            }

            // Salary This Month
            ResultSet rs4 = conn.prepareStatement("SELECT SUM(amount) FROM salary WHERE STR_TO_DATE(month, '%M %Y') BETWEEN DATE_FORMAT(CURDATE(), '%Y-%m-01') AND LAST_DAY(CURDATE())").executeQuery();
            if (rs4.next()) {
                String amount = rs4.getString(1);
                totalSalaryLabel.setText(formatLabel("Salary Paid This Month", (amount != null ? amount : "0") + " BDT"));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load stats: " + e.getMessage());
        }
    }

    private String formatLabel(String title, String value) {
        return "<html><center><h2>" + title + "</h2><br/><h1>" + value + "</h1></center></html>";
    }

    public JPanel getMainPanel() {
        return this;
    }
}
