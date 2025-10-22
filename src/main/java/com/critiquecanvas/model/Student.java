package com.critiquecanvas.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Student {
    private UUID studentID;
    private String profileAddress;
    private String emailAddress;
    private String password;
    private String firstName;
    private String lastName;
    private UUID teacherID;
    private LocalDateTime createdAt;

    public Student() {
        this.studentID = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
    }

    public Student(UUID studentID, String profileAddress, String emailAddress,
                   String password, String firstName, String lastName,
                   UUID teacherID, LocalDateTime createdAt) {
        this.studentID = studentID;
        this.profileAddress = profileAddress;
        this.emailAddress = emailAddress;
        this.password = password;
        this.firstName = firstName;
        this.lastName = lastName;
        this.teacherID = teacherID;
        this.createdAt = createdAt;
    }

    public UUID getStudentID() {
        return studentID;
    }

    public void setStudentID(UUID studentID) {
        this.studentID = studentID;
    }

    public String getProfileAddress() {
        return profileAddress;
    }

    public void setProfileAddress(String profileAddress) {
        this.profileAddress = profileAddress;
    }

    public String getEmailAddress() {
        return emailAddress;
    }

    public void setEmailAddress(String emailAddress) {
        this.emailAddress = emailAddress;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public UUID getTeacherID() {
        return teacherID;
    }

    public void setTeacherID(UUID teacherID) {
        this.teacherID = teacherID;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public String getInitials() {
        String first = (firstName != null && !firstName.isEmpty()) ? firstName.substring(0, 1) : "";
        String last = (lastName != null && !lastName.isEmpty()) ? lastName.substring(0, 1) : "";
        return (first + last).toUpperCase();
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentID=" + studentID +
                ", profileAddress='" + profileAddress + '\'' +
                ", emailAddress='" + emailAddress + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                '}';
    }
}
