package com.critiquecanvas.util;

import com.critiquecanvas.model.Student;
import com.critiquecanvas.model.Teacher;

public class SessionManager {
    private static SessionManager instance;
    private Teacher currentTeacher;
    private Student currentStudent;
    private String userType;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public void loginTeacher(Teacher teacher) {
        this.currentTeacher = teacher;
        this.userType = "TEACHER";
    }

    public void loginStudent(Student student) {
        this.currentStudent = student;
        this.userType = "STUDENT";
    }

    public void logout() {
        this.currentTeacher = null;
        this.currentStudent = null;
        this.userType = null;
    }

    public boolean isLoggedIn() {
        return userType != null;
    }

    public boolean isTeacher() {
        return "TEACHER".equals(userType);
    }

    public boolean isStudent() {
        return "STUDENT".equals(userType);
    }

    public Teacher getCurrentTeacher() {
        return currentTeacher;
    }

    public Student getCurrentStudent() {
        return currentStudent;
    }

    public String getUserType() {
        return userType;
    }
}
