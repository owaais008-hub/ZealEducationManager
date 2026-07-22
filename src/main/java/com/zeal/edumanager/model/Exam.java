package com.zeal.edumanager.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Exam
 * -----------------------------------------------------------------------
 * Java Bean representing a single row in the {@code exams} table.
 * <p>
 * {@code batchName} is a transient display-only field, populated
 * exclusively by {@code ExamDAO} join queries so the list view can show
 * a human-readable batch name without a second lookup.
 * -----------------------------------------------------------------------
 */
public class Exam implements Serializable {

    private static final long serialVersionUID = 1L;

    private int examId;
    private String examName;
    private int batchId;
    private LocalDate examDate;
    private int totalMarks;
    private int passingMarks;
    private String status; // SCHEDULED | COMPLETED | CANCELLED
    private Timestamp createdAt;

    // Transient, join-populated display field (not persisted)
    private String batchName;

    public Exam() {
    }

    public int getExamId() {
        return examId;
    }

    public void setExamId(int examId) {
        this.examId = examId;
    }

    public String getExamName() {
        return examName;
    }

    public void setExamName(String examName) {
        this.examName = examName;
    }

    public int getBatchId() {
        return batchId;
    }

    public void setBatchId(int batchId) {
        this.batchId = batchId;
    }

    public LocalDate getExamDate() {
        return examDate;
    }

    public void setExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public int getTotalMarks() {
        return totalMarks;
    }

    public void setTotalMarks(int totalMarks) {
        this.totalMarks = totalMarks;
    }

    public int getPassingMarks() {
        return passingMarks;
    }

    public void setPassingMarks(int passingMarks) {
        this.passingMarks = passingMarks;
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

    public String getBatchName() {
        return batchName;
    }

    public void setBatchName(String batchName) {
        this.batchName = batchName;
    }
}
