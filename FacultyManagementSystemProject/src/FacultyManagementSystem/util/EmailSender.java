package FacultyManagementSystem.util;

import jakarta.mail.*;
import jakarta.mail.internet.*;

import java.util.Properties;

public class EmailSender {

    // 🔐 আপনার Gmail ও App Password এখানে দিন
    private static final String SENDER_EMAIL = "facubytes02@gmail.com";
    private static final String SENDER_PASSWORD = "aetenevmzncybsov";

    public static boolean sendOtpEmail(String recipientEmail, String otp) {
        try {
            // Mail server settings
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", "smtp.gmail.com");
            props.put("mail.smtp.port", "587");

            Session session = Session.getInstance(props, new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(SENDER_EMAIL));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
            message.setSubject("Your OTP Code - FacuByte Login");

            String content = "<h3>Hello,</h3>"
                    + "<p>Your One Time Password (OTP) is: <b>" + otp + "</b></p>"
                    + "<p>This OTP will expire in 5 minutes.</p>"
                    + "<br><p>Regards,<br>FacuByte Team</p>";

            message.setContent(content, "text/html");

            Transport.send(message);
            return true;

        } catch (MessagingException e) {
            e.printStackTrace();
            return false;
        }
    }
}
