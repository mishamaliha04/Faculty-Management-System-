package FacultyManagementSystem;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class FacultyManagementPanel {
    private JPanel mainPanel;
    private JTextField nameField, deptField, emailField, phoneField;
    private DefaultTableModel tableModel;
    private JTable facultyTable;

    public FacultyManagementPanel() {
        mainPanel = new JPanel(new BorderLayout());

        // Top form panel with light blue background
        JPanel formPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        formPanel.setBackground(new Color(230, 240, 255));

        nameField = new JTextField();
        deptField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();

        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Department:"));
        formPanel.add(deptField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);

        JButton addBtn = new JButton("Add Faculty");
        addBtn.setPreferredSize(new Dimension(120, 30));
        addBtn.setBackground(new Color(102, 153, 255));
        addBtn.setForeground(Color.WHITE);
        addBtn.setFocusPainted(false);
        addBtn.addActionListener(e -> addFaculty());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.setBackground(new Color(230, 240, 255));
        buttonPanel.add(addBtn);

        JLabel listLabel = new JLabel("Faculty List");
        listLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        listLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 0));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(230, 240, 255));
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(topPanel, BorderLayout.NORTH);
        northPanel.add(listLabel, BorderLayout.SOUTH);

        mainPanel.add(northPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Name", "Dept", "Email", "Phone", "Edit", "Delete"}, 0) {
            public boolean isCellEditable(int row, int column) {
                return column == 5 || column == 6;
            }
        };
        facultyTable = new JTable(tableModel);
        mainPanel.add(new JScrollPane(facultyTable), BorderLayout.CENTER);

        facultyTable.getColumn("Edit").setCellRenderer(new ButtonRenderer("Edit"));
        facultyTable.getColumn("Delete").setCellRenderer(new ButtonRenderer("Delete"));

        facultyTable.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = facultyTable.rowAtPoint(e.getPoint());
                int col = facultyTable.columnAtPoint(e.getPoint());

                if (col == 5) {
                    openEditDialog(row);
                } else if (col == 6) {
                    int confirm = JOptionPane.showConfirmDialog(null, "Do you really want to delete this record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
                    if (confirm == JOptionPane.YES_OPTION) {
                        int id = (int) tableModel.getValueAt(row, 0);
                        if (FacultyService.deleteFaculty(id)) {
                            loadFacultyList();
                        } else {
                            JOptionPane.showMessageDialog(null, "Delete failed from database.");
                        }
                    }
                }
            }
        });

        loadFacultyList();
    }

    public JPanel getMainPanel() {
        return mainPanel;
    }

    private void addFaculty() {
        String name = nameField.getText();
        String dept = deptField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();

        if (name.isEmpty() || dept.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, "Please fill in all fields.");
            return;
        }

        Faculty faculty = new Faculty(name, dept, email, phone);
        if (FacultyService.addFaculty(faculty)) {
            JOptionPane.showMessageDialog(mainPanel, "Faculty added!");
            clearFields();
            loadFacultyList();
        } else {
            JOptionPane.showMessageDialog(mainPanel, "Failed to add faculty.");
        }
    }

    private void openEditDialog(int row) {
        JDialog editDialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(mainPanel), "Edit Faculty", true);
        editDialog.setLayout(new GridLayout(5, 2, 10, 10));
        editDialog.setSize(400, 300);
        editDialog.setLocationRelativeTo(mainPanel);

        int id = (int) tableModel.getValueAt(row, 0);
        JTextField editName = new JTextField((String) tableModel.getValueAt(row, 1));
        JTextField editDept = new JTextField((String) tableModel.getValueAt(row, 2));
        JTextField editEmail = new JTextField((String) tableModel.getValueAt(row, 3));
        JTextField editPhone = new JTextField((String) tableModel.getValueAt(row, 4));

        editDialog.add(new JLabel("Name:"));
        editDialog.add(editName);
        editDialog.add(new JLabel("Department:"));
        editDialog.add(editDept);
        editDialog.add(new JLabel("Email:"));
        editDialog.add(editEmail);
        editDialog.add(new JLabel("Phone:"));
        editDialog.add(editPhone);

        JButton saveBtn = new JButton("Save Changes");
        JButton cancelBtn = new JButton("Cancel");

        saveBtn.addActionListener(e -> {
            Faculty updated = new Faculty(id, editName.getText(), editDept.getText(), editEmail.getText(), editPhone.getText());
            if (FacultyService.updateFaculty(updated)) {
                JOptionPane.showMessageDialog(mainPanel, "Faculty updated!");
                loadFacultyList();
                editDialog.dispose();
            } else {
                JOptionPane.showMessageDialog(mainPanel, "Update failed.");
            }
        });

        cancelBtn.addActionListener(e -> editDialog.dispose());

        editDialog.add(saveBtn);
        editDialog.add(cancelBtn);
        editDialog.setVisible(true);
    }

    private void clearFields() {
        nameField.setText("");
        deptField.setText("");
        emailField.setText("");
        phoneField.setText("");
    }

    private void loadFacultyList() {
        tableModel.setRowCount(0);
        for (Faculty f : FacultyService.getAllFaculty()) {
            tableModel.addRow(new Object[]{
                    f.getId(), f.getName(), f.getDepartment(), f.getEmail(), f.getPhone(), "Edit", "Delete"
            });
        }
    }

    class ButtonRenderer extends JButton implements TableCellRenderer {
        public ButtonRenderer(String label) {
            setText(label);
            setOpaque(true);
            setForeground(Color.WHITE);
            setFocusPainted(false);

            if (label.equals("Edit")) {
                setBackground(new Color(102, 153, 255));
            } else if (label.equals("Delete")) {
                setBackground(new Color(220, 53, 69));
            }
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            return this;
        }
    }
}
