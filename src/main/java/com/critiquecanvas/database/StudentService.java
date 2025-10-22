package com.critiquecanvas.database;

import com.critiquecanvas.model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class StudentService {
    private static StudentService instance;
    private final Connection connection;

    private StudentService() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public static StudentService getInstance() {
        if (instance == null) {
            instance = new StudentService();
        }
        return instance;
    }

    public List<Student> getStudentsByTeacher(UUID teacherID) {
        String sql = "SELECT * FROM students WHERE teacherID = ? ORDER BY firstName, lastName";
        List<Student> students = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, teacherID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                students.add(extractStudent(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching students: " + e.getMessage());
        }
        return students;
    }

    public Student getStudentById(UUID studentID) {
        String sql = "SELECT * FROM students WHERE studentID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, studentID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractStudent(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student: " + e.getMessage());
        }
        return null;
    }

    public boolean updateStudent(UUID studentID, String profileAddress, String emailAddress,
                                  String firstName, String lastName) {
        String sql = "UPDATE students SET profileAddress = ?, emailAddress = ?, " +
                     "firstName = ?, lastName = ? WHERE studentID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, profileAddress);
            stmt.setString(2, emailAddress);
            stmt.setString(3, firstName);
            stmt.setString(4, lastName);
            stmt.setObject(5, studentID);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
        }
        return false;
    }

    private Student extractStudent(ResultSet rs) throws SQLException {
        return new Student(
            UUID.fromString(rs.getString("studentID")),
            rs.getString("profileAddress"),
            rs.getString("emailAddress"),
            rs.getString("password"),
            rs.getString("firstName"),
            rs.getString("lastName"),
            rs.getObject("teacherID") != null ? UUID.fromString(rs.getString("teacherID")) : null,
            rs.getTimestamp("createdAt").toLocalDateTime()
        );
    }
}
