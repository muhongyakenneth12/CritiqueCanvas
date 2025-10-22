package com.critiquecanvas.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Feedback {
    private UUID feedbackID;
    private UUID reflectionID;
    private UUID teacherID;
    private String feedbackText;
    private String strengths;
    private String improvements;
    private Integer grade;
    private LocalDateTime feedbackDate;

    public Feedback() {
        this.feedbackID = UUID.randomUUID();
        this.feedbackDate = LocalDateTime.now();
    }

    public Feedback(UUID feedbackID, UUID reflectionID, UUID teacherID,
                    String feedbackText, String strengths, String improvements,
                    Integer grade, LocalDateTime feedbackDate) {
        this.feedbackID = feedbackID;
        this.reflectionID = reflectionID;
        this.teacherID = teacherID;
        this.feedbackText = feedbackText;
        this.strengths = strengths;
        this.improvements = improvements;
        this.grade = grade;
        this.feedbackDate = feedbackDate;
    }

    public UUID getFeedbackID() {
        return feedbackID;
    }

    public void setFeedbackID(UUID feedbackID) {
        this.feedbackID = feedbackID;
    }

    public UUID getReflectionID() {
        return reflectionID;
    }

    public void setReflectionID(UUID reflectionID) {
        this.reflectionID = reflectionID;
    }

    public UUID getTeacherID() {
        return teacherID;
    }

    public void setTeacherID(UUID teacherID) {
        this.teacherID = teacherID;
    }

    public String getFeedbackText() {
        return feedbackText;
    }

    public void setFeedbackText(String feedbackText) {
        this.feedbackText = feedbackText;
    }

    public String getStrengths() {
        return strengths;
    }

    public void setStrengths(String strengths) {
        this.strengths = strengths;
    }

    public String getImprovements() {
        return improvements;
    }

    public void setImprovements(String improvements) {
        this.improvements = improvements;
    }

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        if (grade != null && (grade < 1 || grade > 5)) {
            throw new IllegalArgumentException("Grade must be between 1 and 5");
        }
        this.grade = grade;
    }

    public LocalDateTime getFeedbackDate() {
        return feedbackDate;
    }

    public void setFeedbackDate(LocalDateTime feedbackDate) {
        this.feedbackDate = feedbackDate;
    }

    public void updateFeedback(String feedbackText, String strengths, String improvements, Integer grade) {
        this.feedbackText = feedbackText;
        this.strengths = strengths;
        this.improvements = improvements;
        setGrade(grade);
        this.feedbackDate = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Feedback{" +
                "feedbackID=" + feedbackID +
                ", reflectionID=" + reflectionID +
                ", grade=" + grade +
                ", feedbackDate=" + feedbackDate +
                '}';
    }
}
