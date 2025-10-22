package com.critiquecanvas.database;

import com.critiquecanvas.model.Student;
import com.critiquecanvas.model.Teacher;
import com.critiquecanvas.util.PasswordUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.UUID;

public class AuthService {
    private static AuthService instance;
    private final Connection connection;

    private AuthService() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public static AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public Teacher teacherLogin(String usernameOrEmail, String password) {
        String sql = "SELECT * FROM teachers WHERE (username = ? OR email = ?) LIMIT 1";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, usernameOrEmail);
            stmt.setString(2, usernameOrEmail);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                if (PasswordUtil.verifyPassword(password, storedPassword)) {
                    return extractTeacher(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error during teacher login: " + e.getMessage());
        }
        return null;
    }

    public Student studentLogin(String profileAddress, String emailAddress) {
        String sql = "SELECT * FROM students WHERE profileAddress = ? AND emailAddress = ? LIMIT 1";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, profileAddress);
            stmt.setString(2, emailAddress);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractStudent(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error during student login: " + e.getMessage());
        }
        return null;
    }

    public Teacher registerTeacher(String username, String email, String password,
                                   String firstName, String lastName) {
        String sql = "INSERT INTO teachers (teacherID, username, email, password, firstName, lastName, createdAt) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING *";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            UUID teacherID = UUID.randomUUID();
            String hashedPassword = PasswordUtil.hashPassword(password);

            stmt.setObject(1, teacherID);
            stmt.setString(2, username);
            stmt.setString(3, email);
            stmt.setString(4, hashedPassword);
            stmt.setString(5, firstName);
            stmt.setString(6, lastName);
            stmt.setTimestamp(7, Timestamp.valueOf(LocalDateTime.now()));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractTeacher(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error registering teacher: " + e.getMessage());
        }
        return null;
    }

    public Student registerStudent(String profileAddress, String emailAddress,
                                    String firstName, String lastName, UUID teacherID) {
        String sql = "INSERT INTO students (studentID, profileAddress, emailAddress, password, firstName, lastName, teacherID, createdAt) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING *";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            UUID studentID = UUID.randomUUID();
            String defaultPassword = PasswordUtil.hashPassword("student123");

            stmt.setObject(1, studentID);
            stmt.setString(2, profileAddress);
            stmt.setString(3, emailAddress);
            stmt.setString(4, defaultPassword);
            stmt.setString(5, firstName);
            stmt.setString(6, lastName);
            stmt.setObject(7, teacherID);
            stmt.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Student student = extractStudent(rs);
                createPortfolioForStudent(studentID);
                return student;
            }
        } catch (SQLException e) {
            System.err.println("Error registering student: " + e.getMessage());
        }
        return null;
    }

    private void createPortfolioForStudent(UUID studentID) {
        String sql = "INSERT INTO portfolios (portfolioID, studentID, createdAt) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, UUID.randomUUID());
            stmt.setObject(2, studentID);
            stmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            stmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error creating portfolio: " + e.getMessage());
        }
    }

    private Teacher extractTeacher(ResultSet rs) throws SQLException {
        return new Teacher(
            UUID.fromString(rs.getString("teacherID")),
            rs.getString("username"),
            rs.getString("email"),
            rs.getString("password"),
            rs.getString("firstName"),
            rs.getString("lastName"),
            rs.getTimestamp("createdAt").toLocalDateTime()
        );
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
