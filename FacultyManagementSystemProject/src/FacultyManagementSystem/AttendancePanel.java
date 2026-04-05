package FacultyManagementSystem;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import com.toedter.calendar.JDateChooser;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import javax.swing.table.DefaultTableCellRenderer;

public class AttendancePanel {
    private JPanel mainPanel;
    private JTextField facultyIdField;
    private JDateChooser dateChooser;
    private JComboBox<String> statusBox;
    private JTable attendanceTable;
    private DefaultTableModel tableModel;
    private JScrollPane scrollPane;

    public AttendancePanel() {
        mainPanel = new JPanel(new BorderLayout());

        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        inputPanel.add(new JLabel("Faculty ID:"), gbc);

        gbc.gridx = 1;
        facultyIdField = new JTextField(10);
        inputPanel.add(facultyIdField, gbc);

        gbc.gridx = 2;
        inputPanel.add(new JLabel("Select Date:"), gbc);

        gbc.gridx = 3;
        dateChooser = new JDateChooser();
        dateChooser.setDateFormatString("yyyy-MM-dd");
        dateChooser.setPreferredSize(new Dimension(120, 25));
        inputPanel.add(dateChooser, gbc);

        gbc.gridx = 4;
        inputPanel.add(new JLabel("Status:"), gbc);

        gbc.gridx = 5;
        statusBox = new JComboBox<>(new String[]{"Present", "Absent"});
        inputPanel.add(statusBox, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton markBtn = new JButton("Mark Attendance");
        JButton viewBtn = new JButton("View All");
        JButton individualViewBtn = new JButton("View Individual");
        buttonPanel.add(markBtn);
        buttonPanel.add(viewBtn);
        buttonPanel.add(individualViewBtn);

        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));
        topPanel.add(inputPanel);
        topPanel.add(buttonPanel);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Faculty ID", "Faculty Name", "Date", "Status", "Edit", "Delete"}, 0);
        attendanceTable = new JTable(tableModel) {
            public boolean isCellEditable(int row, int column) {
                return column == 4 || column == 5;
            }
        };

        scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setVisible(false);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel();
        JButton printBtn = new JButton("Print");
        bottomPanel.add(printBtn);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        // === Action Listeners ===
        markBtn.addActionListener(e -> markAttendance());
        viewBtn.addActionListener(e -> viewAllAttendance());
        individualViewBtn.addActionListener(e -> {
            String input = JOptionPane.showInputDialog(mainPanel, "Enter Faculty ID:");
            if (input != null && !input.trim().isEmpty()) {
                viewIndividualAttendance(input.trim());
            }
        });

        printBtn.addActionListener(e -> {
            if (attendanceTable.getRowCount() == 0) {
                JOptionPane.showMessageDialog(mainPanel, "No data to print!");
                return;
            }
            try {
                attendanceTable.print();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(mainPanel, "Print failed.");
            }
        });
    }

    private void markAttendance() {
        try {
            int facultyId = Integer.parseInt(facultyIdField.getText().trim());
            java.util.Date date = dateChooser.getDate();
            if (date == null) {
                JOptionPane.showMessageDialog(mainPanel, "Please select a valid date.");
                return;
            }
            String formattedDate = new SimpleDateFormat("yyyy-MM-dd").format(date);
            String status = statusBox.getSelectedItem().toString();
            Attendance att = new Attendance(facultyId, formattedDate, status);
            if (AttendanceService.markAttendance(att)) {
                JOptionPane.showMessageDialog(mainPanel, "Attendance marked!");
                facultyIdField.setText("");
                dateChooser.setDate(null);
            } else {
                JOptionPane.showMessageDialog(mainPanel, "Failed to mark attendance.");
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainPanel, "Invalid input.");
        }
    }

    private void viewAllAttendance() {
        setupTableModel(false);
        tableModel.setRowCount(0);
        try {
            ArrayList<Attendance> list = AttendanceService.getAllAttendance();
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(mainPanel, "No attendance records found.");
            } else {
                for (Attendance a : list) {
                    String facultyName = FacultyService.getFacultyNameById(a.getFacultyId());
                    tableModel.addRow(new Object[]{
                            a.getFacultyId(), facultyName, a.getDate(), a.getStatus()
                    });
                }
            }
            showTable();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(mainPanel, "Could not load attendance records.");
            e.printStackTrace();
        }
    }

    private void viewIndividualAttendance(String facultyIdStr) {
        setupTableModel(true);
        tableModel.setRowCount(0);
        try {
            int facultyId = Integer.parseInt(facultyIdStr);
            ArrayList<Attendance> list = AttendanceService.getAttendanceByFacultyId(facultyId);
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(mainPanel, "No records found for Faculty ID: " + facultyId);
            } else {
                for (Attendance a : list) {
                    String facultyName = FacultyService.getFacultyNameById(a.getFacultyId());
                    tableModel.addRow(new Object[]{
                            a.getFacultyId(), facultyName, a.getDate(), a.getStatus(), "Edit", "Delete"
                    });
                }
            }
            showTable();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainPanel, "Invalid Faculty ID entered.");
        }
    }

    private void setupTableModel(boolean withEditDelete) {
        if (withEditDelete) {
            tableModel = new DefaultTableModel(new Object[]{"Faculty ID", "Faculty Name", "Date", "Status", "Edit", "Delete"}, 0);
        } else {
            tableModel = new DefaultTableModel(new Object[]{"Faculty ID", "Faculty Name", "Date", "Status"}, 0);
        }
        attendanceTable.setModel(tableModel);
        attendanceTable.getColumn("Status").setCellRenderer(new StatusCellRenderer());

        if (withEditDelete) {
            attendanceTable.getColumn("Edit").setCellRenderer(new ButtonRenderer("Edit", Color.BLUE));
            attendanceTable.getColumn("Edit").setCellEditor(new ButtonEditor(new JCheckBox(), "Edit", (row) -> {
                int facultyId = (int) tableModel.getValueAt(row, 0);
                String date = tableModel.getValueAt(row, 2).toString();
                String currentStatus = tableModel.getValueAt(row, 3).toString();
                String[] options = {"Present", "Absent"};
                String newStatus = (String) JOptionPane.showInputDialog(null,
                        "Update status for Faculty ID " + facultyId + " on " + date,
                        "Edit Attendance", JOptionPane.QUESTION_MESSAGE, null, options, currentStatus);
                if (newStatus != null && !newStatus.equals(currentStatus)) {
                    if (AttendanceService.updateAttendanceStatus(facultyId, date, newStatus)) {
                        tableModel.setValueAt(newStatus, row, 3);
                        JOptionPane.showMessageDialog(null, "Attendance updated successfully.");
                    } else {
                        JOptionPane.showMessageDialog(null, "Failed to update attendance.");
                    }
                }
            }));

            attendanceTable.getColumn("Delete").setCellRenderer(new ButtonRenderer("Delete", Color.RED));
            attendanceTable.getColumn("Delete").setCellEditor(new ButtonEditor(new JCheckBox(), "Delete", (row) -> {
                int facultyId = (int) tableModel.getValueAt(row, 0);
                String date = tableModel.getValueAt(row, 2).toString();
                int confirm = JOptionPane.showConfirmDialog(null,
                        "Are you sure you want to delete attendance for Faculty ID " + facultyId + " on " + date + "?",
                        "Delete Confirmation", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (AttendanceService.deleteAttendance(facultyId, date)) {
                        tableModel.removeRow(row);
                        JOptionPane.showMessageDialog(null, "Attendance deleted successfully.");
                    } else {
                        JOptionPane.showMessageDialog(null, "Failed to delete attendance.");
                    }
                }
            }));
        }
    }

    private void showTable() {
        scrollPane.setVisible(true);
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }
}

// === StatusCellRenderer Class ===
class StatusCellRenderer extends DefaultTableCellRenderer {
    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
                                                   boolean isSelected, boolean hasFocus, int row, int column) {
        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        String status = value.toString();
        c.setForeground("Present".equalsIgnoreCase(status) ? Color.GREEN.darker() :
                "Absent".equalsIgnoreCase(status) ? Color.RED : Color.BLACK);
        c.setBackground(isSelected ? table.getSelectionBackground() : Color.WHITE);
        return c;
    }
}
