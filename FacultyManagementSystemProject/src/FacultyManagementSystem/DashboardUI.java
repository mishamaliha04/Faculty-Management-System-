package FacultyManagementSystem;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;

public class DashboardUI extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private HashMap<String, JPanel> panelMap = new HashMap<>();

    public DashboardUI() {
        setTitle("FacuByte - Admin Dashboard");
        setSize(1300, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // === Sidebar ===
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(230, getHeight()));
        sidebar.setBackground(new Color(240, 243, 255)); // light soft blue
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(210, 210, 210)));

        // === Branding ===
        JLabel brand = new JLabel("FacuByte", SwingConstants.CENTER);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 26));
        brand.setForeground(new Color(45, 45, 60));
        brand.setAlignmentX(Component.CENTER_ALIGNMENT);
        brand.setBorder(BorderFactory.createEmptyBorder(30, 10, 40, 10));
        sidebar.add(brand);

        // === Navigation Buttons ===
        String[] features = {"Dashboard", "Manage Faculty", "Attendance", "Salary", "Search", "Evaluation", "Logout"};

        for (String feature : features) {
            JButton btn = createSidebarButton(feature);
            btn.addActionListener(e -> switchPanel(feature));
            sidebar.add(Box.createVerticalStrut(10)); // space between buttons
            sidebar.add(btn);
        }

        add(sidebar, BorderLayout.WEST);

        // === Content Area ===
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(Color.WHITE);
        add(contentPanel, BorderLayout.CENTER);

        // === Panels for Each Feature ===
        try {
            panelMap.put("Dashboard", new DashboardStatsPanel().getMainPanel());
        } catch (Exception e) {
            panelMap.put("Dashboard", createPlaceholderPanel("Dashboard Panel Failed to Load"));
        }

        try {
            panelMap.put("Manage Faculty", new FacultyManagementPanel().getMainPanel());
        } catch (Exception e) {
            panelMap.put("Manage Faculty", createPlaceholderPanel("Manage Faculty Panel Failed to Load"));
        }

        try {
            panelMap.put("Attendance", new AttendancePanel().getMainPanel());
        } catch (Exception e) {
            panelMap.put("Attendance", createPlaceholderPanel("Attendance Panel Failed to Load"));
        }

        try {
            panelMap.put("Salary", new SalaryPanel().getMainPanel());
        } catch (Exception e) {
            panelMap.put("Salary", createPlaceholderPanel("Salary Panel Failed to Load"));
        }

        try {
            panelMap.put("Search", new SearchComponent().getMainPanel());
        } catch (Exception e) {
            panelMap.put("Search", createPlaceholderPanel("Search Panel Failed to Load"));
        }

        try {
            panelMap.put("Evaluation", new EvaluationPanel().getMainPanel());
        } catch (Exception e) {
            panelMap.put("Evaluation", createPlaceholderPanel("Evaluation Panel Failed to Load"));
        }

        // === Add Panels to CardLayout ===
        for (String key : panelMap.keySet()) {
            if (panelMap.get(key) != null) {
                contentPanel.add(panelMap.get(key), key);
            }
        }

        // === Default View ===
        cardLayout.show(contentPanel, "Dashboard");
        setVisible(true);
    }

    private JButton createSidebarButton(String text) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(200, 40));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        button.setBackground(new Color(100, 130, 200)); // soft blue
        button.setForeground(Color.WHITE);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        button.setBorderPainted(false);
        button.setFocusable(false);
        return button;
    }

    private void switchPanel(String key) {
        if (key.equals("Logout")) {
            new AdminLoginUI();
            dispose();
        } else {
            cardLayout.show(contentPanel, key);
        }
    }

    private JPanel createPlaceholderPanel(String message) {
        JPanel panel = new JPanel(new BorderLayout());
        JLabel label = new JLabel("⚠ " + message, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(Color.RED);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }
}
