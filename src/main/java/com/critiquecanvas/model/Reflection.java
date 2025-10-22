package com.critiquecanvas.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Reflection {
    private UUID reflectionID;
    private UUID studentID;
    private UUID portfolioID;
    private String title;
    private String reflectionType;
    private String content;
    private String tags;
    private String attachmentUrl;
    private LocalDateTime submissionDate;
    private LocalDateTime lastUpdated;
    private String status;

    public enum Status {
        DRAFT("draft"),
        SUBMITTED("submitted"),
        REVIEWED("reviewed");

        private final String value;

        Status(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }

        public static Status fromValue(String value) {
            for (Status s : Status.values()) {
                if (s.value.equalsIgnoreCase(value)) {
                    return s;
                }
            }
            return DRAFT;
        }
    }

    public Reflection() {
        this.reflectionID = UUID.randomUUID();
        this.submissionDate = LocalDateTime.now();
        this.lastUpdated = LocalDateTime.now();
        this.status = Status.DRAFT.getValue();
    }

    public Reflection(UUID reflectionID, UUID studentID, UUID portfolioID,
                      String title, String reflectionType, String content,
                      String tags, String attachmentUrl,
                      LocalDateTime submissionDate, LocalDateTime lastUpdated,
                      String status) {
        this.reflectionID = reflectionID;
        this.studentID = studentID;
        this.portfolioID = portfolioID;
        this.title = title;
        this.reflectionType = reflectionType;
        this.content = content;
        this.tags = tags;
        this.attachmentUrl = attachmentUrl;
        this.submissionDate = submissionDate;
        this.lastUpdated = lastUpdated;
        this.status = status;
    }

    public UUID getReflectionID() {
        return reflectionID;
    }

    public void setReflectionID(UUID reflectionID) {
        this.reflectionID = reflectionID;
    }

    public UUID getStudentID() {
        return studentID;
    }

    public void setStudentID(UUID studentID) {
        this.studentID = studentID;
    }

    public UUID getPortfolioID() {
        return portfolioID;
    }

    public void setPortfolioID(UUID portfolioID) {
        this.portfolioID = portfolioID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getReflectionType() {
        return reflectionType;
    }

    public void setReflectionType(String reflectionType) {
        this.reflectionType = reflectionType;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getAttachmentUrl() {
        return attachmentUrl;
    }

    public void setAttachmentUrl(String attachmentUrl) {
        this.attachmentUrl = attachmentUrl;
    }

    public LocalDateTime getSubmissionDate() {
        return submissionDate;
    }

    public void setSubmissionDate(LocalDateTime submissionDate) {
        this.submissionDate = submissionDate;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void updateContent(String newContent) {
        this.content = newContent;
        this.lastUpdated = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return "Reflection{" +
                "reflectionID=" + reflectionID +
                ", title='" + title + '\'' +
                ", status='" + status + '\'' +
                ", submissionDate=" + submissionDate +
                '}';
    }
}
