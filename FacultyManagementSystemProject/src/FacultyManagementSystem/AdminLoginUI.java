package FacultyManagementSystem;

import FacultyManagementSystem.util.EmailSender;
import FacultyManagementSystem.util.OtpUtil;
import com.formdev.flatlaf.FlatIntelliJLaf;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;

public class AdminLoginUI extends JFrame {
    public AdminLoginUI() {
        setTitle("FacuByte - Admin Login");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 242, 235));
        getContentPane().add(mainPanel);

        // === Header ===
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(new EmptyBorder(10, 20, 10, 20));

        ImageIcon icon = new ImageIcon("src/images/icon.jpg");
        Image scaledIcon = icon.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
        JLabel iconLabel = new JLabel(new ImageIcon(scaledIcon));

        JLabel facuText = new JLabel("Facu");
        facuText.setFont(new Font("Segoe UI", Font.BOLD, 20));
        facuText.setForeground(new Color(153, 51, 255));

        JLabel byteText = new JLabel("Byte");
        byteText.setFont(new Font("Segoe UI", Font.BOLD, 20));
        byteText.setForeground(Color.BLACK);

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        brandPanel.setOpaque(false);
        brandPanel.add(iconLabel);
        brandPanel.add(facuText);
        brandPanel.add(byteText);

        header.add(brandPanel, BorderLayout.WEST);
        mainPanel.add(header, BorderLayout.NORTH);

        // === Content Panel ===
        JPanel contentPanel = new JPanel(new MigLayout("insets 0", "[50%][50%]", "grow"));
        contentPanel.setBackground(new Color(245, 242, 235));
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // === Left Form Panel ===
        JPanel formPanel = new JPanel(new MigLayout("wrap 1", "[fill, 250]", "push[]15[]15[]15[]push"));
        formPanel.setBackground(new Color(245, 242, 235));
        formPanel.setBorder(new EmptyBorder(30, 50, 30, 50));

        JLabel title = new JLabel("Admin Login");
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JTextField emailField = new JTextField();
        emailField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        emailField.setBorder(BorderFactory.createTitledBorder("Email"));

        JButton sendOtpBtn = new JButton("Send OTP");
        sendOtpBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendOtpBtn.setBackground(new Color(40, 60, 40));
        sendOtpBtn.setForeground(Color.WHITE);
        sendOtpBtn.setFocusPainted(false);
        sendOtpBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        sendOtpBtn.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JButton resendOtpBtn = new JButton("Resend OTP");
        resendOtpBtn.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resendOtpBtn.setBackground(new Color(100, 100, 100));
        resendOtpBtn.setForeground(Color.WHITE);
        resendOtpBtn.setFocusPainted(false);
        resendOtpBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        resendOtpBtn.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        formPanel.add(title);
        formPanel.add(emailField);
        formPanel.add(sendOtpBtn);
        formPanel.add(resendOtpBtn);

        // === Right Image Panel ===
        ImageIcon rawIcon = new ImageIcon("src/images/books.png");
        Image scaledImg = rawIcon.getImage().getScaledInstance(350, 300, Image.SCALE_SMOOTH);
        JLabel imageLabel = new JLabel(new ImageIcon(scaledImg));
        imageLabel.setHorizontalAlignment(JLabel.CENTER);

        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setBackground(new Color(245, 242, 235));
        imagePanel.add(imageLabel, BorderLayout.CENTER);

        contentPanel.add(formPanel, "grow");
        contentPanel.add(imagePanel, "grow");

        // === Logic ===
        final String[] currentOtp = {null};
        final String[] lastEmail = {null};

        sendOtpBtn.addActionListener((ActionEvent e) -> {
            String email = emailField.getText().trim();
            if (email.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your email.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try (Connection conn = FacultyManagementSystem.DatabaseConnection.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement("SELECT * FROM admin_users WHERE email = ?");
                stmt.setString(1, email);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    String otp = OtpUtil.generateOtp();
                    OtpUtil.storeOtp(email, otp);
                    boolean sent = EmailSender.sendOtpEmail(email, otp);
                    if (!sent) {
                        JOptionPane.showMessageDialog(this, "Failed to send OTP email.", "Error", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    currentOtp[0] = otp;
                    lastEmail[0] = email;

                    String input = JOptionPane.showInputDialog(this, "Enter the OTP sent to your email:");
                    if (OtpUtil.validateOtp(email, input)) {
                        OtpUtil.clearOtp(email);
                        JOptionPane.showMessageDialog(this, "Login successful!");
                        new DashboardUI().setVisible(true);  // Change to your dashboard
                        this.dispose();
                    } else {
                        JOptionPane.showMessageDialog(this, "Invalid or expired OTP.", "Login Failed", JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Email not registered.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        resendOtpBtn.addActionListener(e -> {
            if (lastEmail[0] != null && currentOtp[0] != null) {
                boolean resent = EmailSender.sendOtpEmail(lastEmail[0], currentOtp[0]);
                if (resent) {
                    JOptionPane.showMessageDialog(this, "OTP resent to your email.");
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to resend OTP.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } else {
                JOptionPane.showMessageDialog(this, "Please enter your email and send OTP first.", "Error", JOptionPane.WARNING_MESSAGE);
            }
        });
        setVisible(true);
    }

    public static void main(String[] args) {
        FlatIntelliJLaf.setup();
        SwingUtilities.invokeLater(() -> new AdminLoginUI().setVisible(true));
    }
}
