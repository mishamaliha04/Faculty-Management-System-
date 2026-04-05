package FacultyManagementSystem;

import java.sql.*;
import java.util.ArrayList;

public class SalaryService {

    public static boolean addSalary(Salary s) {
        try (Connection conn = DatabaseConnection.getConnection()) {

            // First, fetch faculty_name from faculty table
            String nameQuery = "SELECT name FROM faculty WHERE id = ?";
            PreparedStatement nameStmt = conn.prepareStatement(nameQuery);
            nameStmt.setInt(1, s.getFacultyId());
            ResultSet rs = nameStmt.executeQuery();

            String facultyName = null;
            if (rs.next()) {
                facultyName = rs.getString("name");
            } else {
                System.out.println("Faculty ID not found.");
                return false;
            }

            // Now insert into salary table with faculty_name
            String sql = "INSERT INTO salary (faculty_id, faculty_name, month, amount) VALUES (?, ?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, s.getFacultyId());
            stmt.setString(2, facultyName);
            stmt.setString(3, s.getMonth());
            stmt.setDouble(4, s.getAmount());

            return stmt.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static ArrayList<Salary> getAllSalaries() {
        ArrayList<Salary> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "SELECT * FROM salary";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                list.add(new Salary(
                        rs.getInt("id"),
                        rs.getInt("faculty_id"),
                        rs.getString("month"),
                        rs.getDouble("amount")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}
