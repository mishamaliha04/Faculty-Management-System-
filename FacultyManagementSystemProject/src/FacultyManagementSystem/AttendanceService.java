package FacultyManagementSystem;

import java.sql.*;
import java.util.ArrayList;

public class AttendanceService {

    public static boolean markAttendance(Attendance att) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO attendance (faculty_id, date, status) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, att.getFacultyId());
            stmt.setString(2, att.getDate());
            stmt.setString(3, att.getStatus());
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static ArrayList<Attendance> getAllAttendance() {
        ArrayList<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                list.add(new Attendance(
                        rs.getInt("id"),
                        rs.getInt("faculty_id"),
                        rs.getString("date"),
                        rs.getString("status")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static ArrayList<Attendance> getAttendanceByFacultyId(int facultyId) {
        ArrayList<Attendance> list = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE faculty_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, facultyId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Attendance(
                        rs.getInt("id"),
                        rs.getInt("faculty_id"),
                        rs.getString("date"),
                        rs.getString("status")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public static boolean updateAttendanceStatus(int facultyId, String date, String newStatus) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DatabaseConnection.getConnection();
            String sql = "UPDATE attendance SET status = ? WHERE faculty_id = ? AND date = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, newStatus);
            stmt.setInt(2, facultyId);
            stmt.setString(3, date);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }

    public static boolean deleteAttendance(int facultyId, String date) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DatabaseConnection.getConnection();
            String sql = "DELETE FROM attendance WHERE faculty_id = ? AND date = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, facultyId);
            stmt.setString(2, date);
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
    }
}
