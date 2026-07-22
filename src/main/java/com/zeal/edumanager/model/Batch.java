package com.zeal.edumanager.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Batch
 * -----------------------------------------------------------------------
 * Java Bean representing a single row in the {@code batches} table.
 * <p>
 * {@code courseName} and {@code facultyName} are transient display-only
 * fields, populated exclusively by {@code BatchDAO} join queries so the
 * list view can show human-readable names without a second lookup.
 * -----------------------------------------------------------------------
 */
public class Batch implements Serializable {

    private static final long serialVersionUID = 1L;

    private int batchId;
    private String batchName;
    private int courseId;
    private int facultyId;
    private LocalDate startDate;
    private LocalDate endDate;
    private String timing;
    private String status; // UPCOMING | ONGOING | COMPLETED | CANCELLED
    private Timestamp createdAt;

    // Transient, join-populated display fields (not persisted)
    private String courseName;
    private String facultyName;

    public Batch() {
    }

    public int getBatchId() {
        return batchId;
    }

    public void setBatchId(int batchId) {
        this.batchId = batchId;
    }

    public String getBatchName() {
        return batchName;
    }

    public void setBatchName(String batchName) {
        this.batchName = batchName;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public int getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(int facultyId) {
        this.facultyId = facultyId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getTiming() {
        return timing;
    }

    public void setTiming(String timing) {
        this.timing = timing;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getFacultyName() {
        return facultyName;
    }

    public void setFacultyName(String facultyName) {
        this.facultyName = facultyName;
    }
}
