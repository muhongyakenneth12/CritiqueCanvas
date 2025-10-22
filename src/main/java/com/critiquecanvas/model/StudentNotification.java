package com.critiquecanvas.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class StudentNotification {
    private UUID notificationID;
    private UUID studentID;
    private String message;
    private boolean isRead;
    private LocalDateTime dateSent;

    public StudentNotification() {
        this.notificationID = UUID.randomUUID();
        this.isRead = false;
        this.dateSent = LocalDateTime.now();
    }

    public StudentNotification(UUID notificationID, UUID studentID, String message,
                               boolean isRead, LocalDateTime dateSent) {
        this.notificationID = notificationID;
        this.studentID = studentID;
        this.message = message;
        this.isRead = isRead;
        this.dateSent = dateSent;
    }

    public UUID getNotificationID() {
        return notificationID;
    }

    public void setNotificationID(UUID notificationID) {
        this.notificationID = notificationID;
    }

    public UUID getStudentID() {
        return studentID;
    }

    public void setStudentID(UUID studentID) {
        this.studentID = studentID;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public LocalDateTime getDateSent() {
        return dateSent;
    }

    public void setDateSent(LocalDateTime dateSent) {
        this.dateSent = dateSent;
    }

    public void markAsRead() {
        this.isRead = true;
    }

    @Override
    public String toString() {
        return "StudentNotification{" +
                "notificationID=" + notificationID +
                ", message='" + message + '\'' +
                ", isRead=" + isRead +
                ", dateSent=" + dateSent +
                '}';
    }
}
