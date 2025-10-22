package com.critiquecanvas.database;

import com.critiquecanvas.model.Reflection;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ReflectionService {
    private static ReflectionService instance;
    private final Connection connection;

    private ReflectionService() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public static ReflectionService getInstance() {
        if (instance == null) {
            instance = new ReflectionService();
        }
        return instance;
    }

    public Reflection createReflection(UUID studentID, UUID portfolioID, String title,
                                       String reflectionType, String content, String tags,
                                       String attachmentUrl) {
        String sql = "INSERT INTO reflections (reflectionID, studentID, portfolioID, title, reflectionType, " +
                     "content, tags, attachmentUrl, submissionDate, lastUpdated, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING *";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            UUID reflectionID = UUID.randomUUID();
            LocalDateTime now = LocalDateTime.now();

            stmt.setObject(1, reflectionID);
            stmt.setObject(2, studentID);
            stmt.setObject(3, portfolioID);
            stmt.setString(4, title);
            stmt.setString(5, reflectionType);
            stmt.setString(6, content);
            stmt.setString(7, tags);
            stmt.setString(8, attachmentUrl);
            stmt.setTimestamp(9, Timestamp.valueOf(now));
            stmt.setTimestamp(10, Timestamp.valueOf(now));
            stmt.setString(11, Reflection.Status.DRAFT.getValue());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return extractReflection(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error creating reflection: " + e.getMessage());
        }
        return null;
    }

    public List<Reflection> getReflectionsByStudent(UUID studentID) {
        String sql = "SELECT * FROM reflections WHERE studentID = ? ORDER BY lastUpdated DESC";
        List<Reflection> reflections = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, studentID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                reflections.add(extractReflection(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching reflections: " + e.getMessage());
        }
        return reflections;
    }

    public List<Reflection> getSubmittedReflectionsByTeacher(UUID teacherID) {
        String sql = "SELECT r.* FROM reflections r " +
                     "JOIN students s ON r.studentID = s.studentID " +
                     "WHERE s.teacherID = ? AND r.status = 'submitted' " +
                     "ORDER BY r.submissionDate DESC";
        List<Reflection> reflections = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, teacherID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                reflections.add(extractReflection(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching submitted reflections: " + e.getMessage());
        }
        return reflections;
    }

    public boolean updateReflection(UUID reflectionID, String title, String reflectionType,
                                    String content, String tags, String attachmentUrl) {
        String sql = "UPDATE reflections SET title = ?, reflectionType = ?, content = ?, " +
                     "tags = ?, attachmentUrl = ?, lastUpdated = ? WHERE reflectionID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, title);
            stmt.setString(2, reflectionType);
            stmt.setString(3, content);
            stmt.setString(4, tags);
            stmt.setString(5, attachmentUrl);
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setObject(7, reflectionID);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reflection: " + e.getMessage());
        }
        return false;
    }

    public boolean updateReflectionStatus(UUID reflectionID, String status) {
        String sql = "UPDATE reflections SET status = ?, lastUpdated = ? WHERE reflectionID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setObject(3, reflectionID);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reflection status: " + e.getMessage());
        }
        return false;
    }

    public boolean deleteReflection(UUID reflectionID) {
        String sql = "DELETE FROM reflections WHERE reflectionID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, reflectionID);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting reflection: " + e.getMessage());
        }
        return false;
    }

    public Reflection getReflectionById(UUID reflectionID) {
        String sql = "SELECT * FROM reflections WHERE reflectionID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, reflectionID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractReflection(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching reflection: " + e.getMessage());
        }
        return null;
    }

    private Reflection extractReflection(ResultSet rs) throws SQLException {
        return new Reflection(
            UUID.fromString(rs.getString("reflectionID")),
            UUID.fromString(rs.getString("studentID")),
            UUID.fromString(rs.getString("portfolioID")),
            rs.getString("title"),
            rs.getString("reflectionType"),
            rs.getString("content"),
            rs.getString("tags"),
            rs.getString("attachmentUrl"),
            rs.getTimestamp("submissionDate").toLocalDateTime(),
            rs.getTimestamp("lastUpdated").toLocalDateTime(),
            rs.getString("status")
        );
    }
}
