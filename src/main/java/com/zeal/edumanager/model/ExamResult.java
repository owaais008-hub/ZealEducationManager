package com.zeal.edumanager.model;

import java.io.Serializable;

/**
 * ExamResult
 * -----------------------------------------------------------------------
 * Java Bean representing a single row in the {@code exam_results} table.
 * Carries the marks a candidate obtained in a specific exam, plus the
 * auto-computed PASS/FAIL result status.
 * <p>
 * {@code candidateName} and {@code examName} are transient join fields,
 * populated by DAO queries for display purposes only.
 * -----------------------------------------------------------------------
 */
public class ExamResult implements Serializable {

    private static final long serialVersionUID = 1L;

    private int resultId;
    private int examId;
    private int candidateId;
    private int marksObtained;
    private String resultStatus; // PASS | FAIL
    private String remarks;

    // Transient join fields (not persisted)
    private String candidateName;
    private String examName;
    private int totalMarks;
    private int passingMarks;

    public ExamResult() {
    }

    public int getResultId() { return resultId; }
    public void setResultId(int resultId) { this.resultId = resultId; }

    public int getExamId() { return examId; }
    public void setExamId(int examId) { this.examId = examId; }

    public int getCandidateId() { return candidateId; }
    public void setCandidateId(int candidateId) { this.candidateId = candidateId; }

    public int getMarksObtained() { return marksObtained; }
    public void setMarksObtained(int marksObtained) { this.marksObtained = marksObtained; }

    public String getResultStatus() { return resultStatus; }
    public void setResultStatus(String resultStatus) { this.resultStatus = resultStatus; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getCandidateName() { return candidateName; }
    public void setCandidateName(String candidateName) { this.candidateName = candidateName; }

    public String getExamName() { return examName; }
    public void setExamName(String examName) { this.examName = examName; }

    public int getTotalMarks() { return totalMarks; }
    public void setTotalMarks(int totalMarks) { this.totalMarks = totalMarks; }

    public int getPassingMarks() { return passingMarks; }
    public void setPassingMarks(int passingMarks) { this.passingMarks = passingMarks; }
}
