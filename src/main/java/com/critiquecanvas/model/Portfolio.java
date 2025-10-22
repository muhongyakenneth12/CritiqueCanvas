package com.critiquecanvas.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Portfolio {
    private UUID portfolioID;
    private UUID studentID;
    private LocalDateTime createdAt;
    private List<Reflection> reflections;

    public Portfolio() {
        this.portfolioID = UUID.randomUUID();
        this.createdAt = LocalDateTime.now();
        this.reflections = new ArrayList<>();
    }

    public Portfolio(UUID portfolioID, UUID studentID, LocalDateTime createdAt) {
        this.portfolioID = portfolioID;
        this.studentID = studentID;
        this.createdAt = createdAt;
        this.reflections = new ArrayList<>();
    }

    public UUID getPortfolioID() {
        return portfolioID;
    }

    public void setPortfolioID(UUID portfolioID) {
        this.portfolioID = portfolioID;
    }

    public UUID getStudentID() {
        return studentID;
    }

    public void setStudentID(UUID studentID) {
        this.studentID = studentID;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<Reflection> getReflections() {
        return reflections;
    }

    public void setReflections(List<Reflection> reflections) {
        this.reflections = reflections;
    }

    public void addReflection(Reflection reflection) {
        this.reflections.add(reflection);
    }

    public void removeReflection(Reflection reflection) {
        this.reflections.remove(reflection);
    }

    @Override
    public String toString() {
        return "Portfolio{" +
                "portfolioID=" + portfolioID +
                ", studentID=" + studentID +
                ", reflectionCount=" + reflections.size() +
                '}';
    }
}
