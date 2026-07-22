package com.zeal.edumanager.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Candidate
 * -----------------------------------------------------------------------
 * Java Bean representing a single row in the {@code candidates} table.
 * <p>
 * {@code courseName} and {@code batchName} are transient display-only
 * fields, populated exclusively by {@code CandidateDAO} join queries so
 * the list view can show human-readable names without a second lookup.
 * They are never written back to the database.
 * -----------------------------------------------------------------------
 */
public class Candidate implements Serializable {

    private static final long serialVersionUID = 1L;

    private int candidateId;
    private String fullName;
    private String email;
    private String phone;
    private LocalDate dob;
    private String gender;   // MALE | FEMALE | OTHER
    private String address;
    private int courseId;
    private Integer batchId; // nullable - a candidate may not yet be assigned to a batch
    private String status;   // ACTIVE | COMPLETED | DROPPED
    
    // New Administrative & Financial Fields
    private double outstandingFee;
    private int installmentsPaid;
    private double discountGiven;
    private String fineDetails;
    private String paymentMode;
    private String materialIssued;
    private boolean appliedForCertificate;
    private String breakOfStudent;
    private int hoursWorked;
    private String commentsSuggestions;

    private Timestamp createdAt;

    // Transient, join-populated display fields (not persisted)
    private String courseName;
    private String batchName;

    /**
     * Default no-argument constructor for bean-style instantiation.
     */
    public Candidate() {
    }

    public int getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(int candidateId) {
        this.candidateId = candidateId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public LocalDate getDob() {
        return dob;
    }

    public void setDob(LocalDate dob) {
        this.dob = dob;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public Integer getBatchId() {
        return batchId;
    }

    public void setBatchId(Integer batchId) {
        this.batchId = batchId;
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

    public String getBatchName() {
        return batchName;
    }

    public void setBatchName(String batchName) {
        this.batchName = batchName;
    }

    public double getOutstandingFee() { return outstandingFee; }
    public void setOutstandingFee(double outstandingFee) { this.outstandingFee = outstandingFee; }

    public int getInstallmentsPaid() { return installmentsPaid; }
    public void setInstallmentsPaid(int installmentsPaid) { this.installmentsPaid = installmentsPaid; }

    public double getDiscountGiven() { return discountGiven; }
    public void setDiscountGiven(double discountGiven) { this.discountGiven = discountGiven; }

    public String getFineDetails() { return fineDetails; }
    public void setFineDetails(String fineDetails) { this.fineDetails = fineDetails; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getMaterialIssued() { return materialIssued; }
    public void setMaterialIssued(String materialIssued) { this.materialIssued = materialIssued; }

    public boolean isAppliedForCertificate() { return appliedForCertificate; }
    public void setAppliedForCertificate(boolean appliedForCertificate) { this.appliedForCertificate = appliedForCertificate; }

    public String getBreakOfStudent() { return breakOfStudent; }
    public void setBreakOfStudent(String breakOfStudent) { this.breakOfStudent = breakOfStudent; }

    public int getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(int hoursWorked) { this.hoursWorked = hoursWorked; }

    public String getCommentsSuggestions() { return commentsSuggestions; }
    public void setCommentsSuggestions(String commentsSuggestions) { this.commentsSuggestions = commentsSuggestions; }
}
