package com.critiquecanvas.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class TeacherNotification {
    private UUID notificationID;
    private UUID teacherID;
    private String message;
    private boolean isRead;
    private LocalDateTime dateSent;

    public TeacherNotification() {
        this.notificationID = UUID.randomUUID();
        this.isRead = false;
        this.dateSent = LocalDateTime.now();
    }

    public TeacherNotification(UUID notificationID, UUID teacherID, String message,
                               boolean isRead, LocalDateTime dateSent) {
        this.notificationID = notificationID;
        this.teacherID = teacherID;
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

    public UUID getTeacherID() {
        return teacherID;
    }

    public void setTeacherID(UUID teacherID) {
        this.teacherID = teacherID;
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
        return "TeacherNotification{" +
                "notificationID=" + notificationID +
                ", message='" + message + '\'' +
                ", isRead=" + isRead +
                ", dateSent=" + dateSent +
                '}';
    }
}
