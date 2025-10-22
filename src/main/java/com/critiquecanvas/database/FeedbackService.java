package com.critiquecanvas.database;

import com.critiquecanvas.model.Feedback;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FeedbackService {
    private static FeedbackService instance;
    private final Connection connection;

    private FeedbackService() {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    public static FeedbackService getInstance() {
        if (instance == null) {
            instance = new FeedbackService();
        }
        return instance;
    }

    public Feedback createFeedback(UUID reflectionID, UUID teacherID, String feedbackText,
                                    String strengths, String improvements, Integer grade) {
        String sql = "INSERT INTO feedback (feedbackID, reflectionID, teacherID, feedbackText, " +
                     "strengths, improvements, grade, feedbackDate) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING *";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            UUID feedbackID = UUID.randomUUID();

            stmt.setObject(1, feedbackID);
            stmt.setObject(2, reflectionID);
            stmt.setObject(3, teacherID);
            stmt.setString(4, feedbackText);
            stmt.setString(5, strengths);
            stmt.setString(6, improvements);
            stmt.setInt(7, grade);
            stmt.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now()));

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                ReflectionService.getInstance().updateReflectionStatus(reflectionID, "reviewed");
                return extractFeedback(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error creating feedback: " + e.getMessage());
        }
        return null;
    }

    public Feedback getFeedbackByReflection(UUID reflectionID) {
        String sql = "SELECT * FROM feedback WHERE reflectionID = ? LIMIT 1";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, reflectionID);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return extractFeedback(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching feedback: " + e.getMessage());
        }
        return null;
    }

    public List<Feedback> getFeedbackByTeacher(UUID teacherID) {
        String sql = "SELECT * FROM feedback WHERE teacherID = ? ORDER BY feedbackDate DESC";
        List<Feedback> feedbackList = new ArrayList<>();

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setObject(1, teacherID);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                feedbackList.add(extractFeedback(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching feedback: " + e.getMessage());
        }
        return feedbackList;
    }

    public boolean updateFeedback(UUID feedbackID, String feedbackText, String strengths,
                                   String improvements, Integer grade) {
        String sql = "UPDATE feedback SET feedbackText = ?, strengths = ?, improvements = ?, " +
                     "grade = ?, feedbackDate = ? WHERE feedbackID = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, feedbackText);
            stmt.setString(2, strengths);
            stmt.setString(3, improvements);
            stmt.setInt(4, grade);
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setObject(6, feedbackID);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating feedback: " + e.getMessage());
        }
        return false;
    }

    private Feedback extractFeedback(ResultSet rs) throws SQLException {
        return new Feedback(
            UUID.fromString(rs.getString("feedbackID")),
            UUID.fromString(rs.getString("reflectionID")),
            UUID.fromString(rs.getString("teacherID")),
            rs.getString("feedbackText"),
            rs.getString("strengths"),
            rs.getString("improvements"),
            rs.getInt("grade"),
            rs.getTimestamp("feedbackDate").toLocalDateTime()
        );
    }
}
