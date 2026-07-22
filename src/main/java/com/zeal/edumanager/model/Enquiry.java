package com.zeal.edumanager.model;

import java.io.Serializable;
import java.sql.Timestamp;
import java.time.LocalDate;

/**
 * Enquiry
 * -----------------------------------------------------------------------
 * Java Bean representing a single row in the {@code enquiries} table.
 * <p>
 * {@code courseName} is a transient display-only field, populated
 * exclusively by {@code EnquiryDAO} join queries so the list view can
 * show a human-readable course name without a second lookup. It may be
 * null if the enquiry has no associated course.
 * -----------------------------------------------------------------------
 */
public class Enquiry implements Serializable {

    private static final long serialVersionUID = 1L;

    private int enquiryId;
    private String fullName;
    private String email;
    private String phone;
    private Integer courseInterestedId; // nullable
    private String message;
    private LocalDate followUpDate;
    private String status; // NEW | IN_PROGRESS | CONVERTED | CLOSED
    private Timestamp createdAt;

    // Transient, join-populated display field (not persisted)
    private String courseName;

    public Enquiry() {
    }

    public int getEnquiryId() {
        return enquiryId;
    }

    public void setEnquiryId(int enquiryId) {
        this.enquiryId = enquiryId;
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

    public Integer getCourseInterestedId() {
        return courseInterestedId;
    }

    public void setCourseInterestedId(Integer courseInterestedId) {
        this.courseInterestedId = courseInterestedId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(LocalDate followUpDate) {
        this.followUpDate = followUpDate;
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
}
