package FacultyManagementSystem.util;

import java.util.HashMap;
import java.util.Map;

public class OtpUtil {
    private static final Map<String, String> otpMap = new HashMap<>();
    private static final Map<String, Long> otpTimestamp = new HashMap<>();
    private static final long OTP_EXPIRY_MS = 5 * 60 * 1000; // 5 minutes

    // Generate a random 6-digit OTP
    public static String generateOtp() {
        int otp = 100000 + (int) (Math.random() * 900000);
        return String.valueOf(otp);
    }

    // Store OTP with timestamp
    public static void storeOtp(String email, String otp) {
        otpMap.put(email, otp);
        otpTimestamp.put(email, System.currentTimeMillis());
    }

    // Validate OTP with expiry check
    public static boolean validateOtp(String email, String enteredOtp) {
        String storedOtp = otpMap.get(email);
        Long timestamp = otpTimestamp.get(email);

        if (storedOtp == null || timestamp == null) return false;

        long now = System.currentTimeMillis();
        if ((now - timestamp) > OTP_EXPIRY_MS) {
            otpMap.remove(email);
            otpTimestamp.remove(email);
            return false; // expired
        }

        return storedOtp.equals(enteredOtp);
    }

    // Clear OTP
    public static void clearOtp(String email) {
        otpMap.remove(email);
        otpTimestamp.remove(email);
    }
}
