package com.zeal.edumanager.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.zeal.edumanager.util.DBConnection;

/**
 * ReportDAO
 * -----------------------------------------------------------------------
 * Data Access Object backing the read-only Reports module. Runs aggregate
 * SELECT ... GROUP BY queries plus financial summaries for all report
 * categories defined in the requirements.
 * -----------------------------------------------------------------------
 */
public class ReportDAO {

    // ----------------------------------------------------------------
    // Summary Counts (Dashboard + Reports header)
    // ----------------------------------------------------------------

    public Map<String, Integer> getSummaryCounts() throws SQLException {
        Map<String, Integer> summary = new LinkedHashMap<>();
        summary.put("candidates",     scalarCount("SELECT COUNT(*) FROM candidates"));
        summary.put("activeFaculty",  scalarCount("SELECT COUNT(*) FROM faculty WHERE status = 'ACTIVE'"));
        summary.put("ongoingBatches", scalarCount("SELECT COUNT(*) FROM batches WHERE status = 'ONGOING'"));
        summary.put("newEnquiries",   scalarCount("SELECT COUNT(*) FROM enquiries WHERE status = 'NEW'"));
        return summary;
    }

    // ----------------------------------------------------------------
    // Financial Summary (single decimal values)
    // ----------------------------------------------------------------

    public Map<String, Double> getFinancialSummary() throws SQLException {
        Map<String, Double> fin = new LinkedHashMap<>();
        fin.put("totalOutstandingFee", scalarDecimal("SELECT COALESCE(SUM(outstanding_fee),0) FROM candidates"));
        fin.put("totalDiscountGiven",  scalarDecimal("SELECT COALESCE(SUM(discount_given),0) FROM candidates"));
        fin.put("totalInstallments",   scalarDecimal("SELECT COALESCE(SUM(installments_paid),0) FROM candidates"));
        fin.put("feesCollected",       scalarDecimal(
            "SELECT COALESCE(SUM(co.fees - c.outstanding_fee - c.discount_given), 0) " +
            "FROM candidates c JOIN courses co ON c.course_id = co.course_id"));
        fin.put("totalCourseFees",     scalarDecimal(
            "SELECT COALESCE(SUM(co.fees),0) FROM candidates c JOIN courses co ON c.course_id = co.course_id"));
        return fin;
    }

    // ----------------------------------------------------------------
    // Student Detail Reports
    // ----------------------------------------------------------------

    /** Candidates registered month-wise (last 12 months). */
    public Map<String, Integer> countCandidatesByMonth() throws SQLException {
        String sql = "SELECT DATE_FORMAT(created_at,'%b %Y') AS label, COUNT(*) AS total " +
                     "FROM candidates " +
                     "WHERE created_at >= DATE_SUB(NOW(), INTERVAL 12 MONTH) " +
                     "GROUP BY YEAR(created_at), MONTH(created_at) " +
                     "ORDER BY YEAR(created_at), MONTH(created_at)";
        return runGroupByQuery(sql, "label");
    }

    /** Candidates registered year-wise. */
    public Map<String, Integer> countCandidatesByYear() throws SQLException {
        String sql = "SELECT DATE_FORMAT(created_at,'%Y') AS label, COUNT(*) AS total " +
                     "FROM candidates " +
                     "GROUP BY YEAR(created_at) " +
                     "ORDER BY YEAR(created_at)";
        return runGroupByQuery(sql, "label");
    }

    /** Candidates grouped by course. */
    public Map<String, Integer> countCandidatesByCourse() throws SQLException {
        String sql = "SELECT co.course_name, COUNT(c.candidate_id) AS total " +
                     "FROM courses co LEFT JOIN candidates c ON c.course_id = co.course_id " +
                     "GROUP BY co.course_id, co.course_name ORDER BY total DESC";
        return runGroupByQuery(sql, "course_name");
    }

    /** Candidates grouped by status. */
    public Map<String, Integer> countCandidatesByStatus() throws SQLException {
        String sql = "SELECT status, COUNT(*) AS total FROM candidates GROUP BY status ORDER BY status";
        return runGroupByQuery(sql, "status");
    }

    /** Candidates grouped by batch. */
    public Map<String, Integer> countCandidatesByBatch() throws SQLException {
        String sql = "SELECT COALESCE(b.batch_name,'Unassigned') AS label, COUNT(c.candidate_id) AS total " +
                     "FROM candidates c LEFT JOIN batches b ON c.batch_id = b.batch_id " +
                     "GROUP BY b.batch_id, b.batch_name ORDER BY total DESC";
        return runGroupByQuery(sql, "label");
    }

    /** Candidates who applied for certificate. */
    public int countCertificateApplicants() throws SQLException {
        return scalarCount("SELECT COUNT(*) FROM candidates WHERE applied_for_certificate = TRUE");
    }

    // ----------------------------------------------------------------
    // Financial Reports
    // ----------------------------------------------------------------

    /** Outstanding fee per candidate (top 20). */
    public List<Map<String, Object>> getOutstandingFeeDetails() throws SQLException {
        String sql = "SELECT c.full_name, co.course_name, COALESCE(b.batch_name,'--') AS batch_name, " +
                     "c.outstanding_fee, c.installments_paid, c.payment_mode " +
                     "FROM candidates c " +
                     "JOIN courses co ON c.course_id = co.course_id " +
                     "LEFT JOIN batches b ON c.batch_id = b.batch_id " +
                     "WHERE c.outstanding_fee > 0 ORDER BY c.outstanding_fee DESC LIMIT 20";
        return runDetailQuery(sql, new String[]{"full_name","course_name","batch_name","outstanding_fee","installments_paid","payment_mode"});
    }

    /** Candidates who have fine details recorded. */
    public List<Map<String, Object>> getFineDetails() throws SQLException {
        String sql = "SELECT c.full_name, co.course_name, c.fine_details " +
                     "FROM candidates c JOIN courses co ON c.course_id = co.course_id " +
                     "WHERE c.fine_details IS NOT NULL AND c.fine_details != '' " +
                     "ORDER BY c.full_name";
        return runDetailQuery(sql, new String[]{"full_name","course_name","fine_details"});
    }

    /** Discount given per candidate. */
    public List<Map<String, Object>> getDiscountDetails() throws SQLException {
        String sql = "SELECT c.full_name, co.course_name, c.discount_given " +
                     "FROM candidates c JOIN courses co ON c.course_id = co.course_id " +
                     "WHERE c.discount_given > 0 ORDER BY c.discount_given DESC";
        return runDetailQuery(sql, new String[]{"full_name","course_name","discount_given"});
    }

    // ----------------------------------------------------------------
    // Batch Reports
    // ----------------------------------------------------------------

    /** Batches grouped by status. */
    public Map<String, Integer> countBatchesByStatus() throws SQLException {
        String sql = "SELECT status, COUNT(*) AS total FROM batches GROUP BY status ORDER BY status";
        return runGroupByQuery(sql, "status");
    }

    /** Batches starting within next 30 days. */
    public List<Map<String, Object>> getStartingBatches() throws SQLException {
        String sql = "SELECT b.batch_name, co.course_name, f.full_name AS faculty_name, b.start_date, b.timing, b.status " +
                     "FROM batches b JOIN courses co ON b.course_id = co.course_id " +
                     "JOIN faculty f ON b.faculty_id = f.faculty_id " +
                     "WHERE b.start_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY) " +
                     "ORDER BY b.start_date";
        return runDetailQuery(sql, new String[]{"batch_name","course_name","faculty_name","start_date","timing","status"});
    }

    /** Batches ending within next 30 days. */
    public List<Map<String, Object>> getEndingBatches() throws SQLException {
        String sql = "SELECT b.batch_name, co.course_name, f.full_name AS faculty_name, b.end_date, b.timing, b.status " +
                     "FROM batches b JOIN courses co ON b.course_id = co.course_id " +
                     "JOIN faculty f ON b.faculty_id = f.faculty_id " +
                     "WHERE b.end_date BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 30 DAY) " +
                     "ORDER BY b.end_date";
        return runDetailQuery(sql, new String[]{"batch_name","course_name","faculty_name","end_date","timing","status"});
    }

    /** Student count per batch. */
    public List<Map<String, Object>> getStudentsPerBatch() throws SQLException {
        String sql = "SELECT b.batch_name, co.course_name, f.full_name AS faculty_name, " +
                     "b.timing, b.status, COUNT(c.candidate_id) AS total_students " +
                     "FROM batches b JOIN courses co ON b.course_id = co.course_id " +
                     "JOIN faculty f ON b.faculty_id = f.faculty_id " +
                     "LEFT JOIN candidates c ON c.batch_id = b.batch_id " +
                     "GROUP BY b.batch_id ORDER BY b.batch_name";
        return runDetailQuery(sql, new String[]{"batch_name","course_name","faculty_name","timing","status","total_students"});
    }

    // ----------------------------------------------------------------
    // Exam Reports
    // ----------------------------------------------------------------

    /** Exam results grouped by pass/fail. */
    public Map<String, Integer> countExamResultsByStatus() throws SQLException {
        String sql = "SELECT result_status, COUNT(*) AS total FROM exam_results GROUP BY result_status";
        return runGroupByQuery(sql, "result_status");
    }

    /** Enquiries grouped by status. */
    public Map<String, Integer> countEnquiriesByStatus() throws SQLException {
        String sql = "SELECT status, COUNT(*) AS total FROM enquiries GROUP BY status ORDER BY status";
        return runGroupByQuery(sql, "status");
    }

    /** Detailed exam results per batch. */
    public List<Map<String, Object>> getExamResultDetails() throws SQLException {
        String sql = "SELECT e.exam_name, b.batch_name, co.course_name, e.exam_date, " +
                     "e.total_marks, e.passing_marks, e.status AS exam_status, " +
                     "COUNT(r.result_id) AS total_appeared, " +
                     "SUM(CASE WHEN r.result_status='PASS' THEN 1 ELSE 0 END) AS passed, " +
                     "SUM(CASE WHEN r.result_status='FAIL' THEN 1 ELSE 0 END) AS failed " +
                     "FROM exams e JOIN batches b ON e.batch_id = b.batch_id " +
                     "JOIN courses co ON b.course_id = co.course_id " +
                     "LEFT JOIN exam_results r ON r.exam_id = e.exam_id " +
                     "GROUP BY e.exam_id ORDER BY e.exam_date DESC";
        return runDetailQuery(sql, new String[]{"exam_name","batch_name","course_name","exam_date",
                "total_marks","passing_marks","exam_status","total_appeared","passed","failed"});
    }

    // ----------------------------------------------------------------
    // Private Helpers
    // ----------------------------------------------------------------

    private Map<String, Integer> runGroupByQuery(String sql, String labelColumn) throws SQLException {
        Map<String, Integer> results = new LinkedHashMap<>();
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String label = rs.getString(labelColumn);
                results.put(label != null ? label : "Unspecified", rs.getInt("total"));
            }
        }
        return results;
    }

    private List<Map<String, Object>> runDetailQuery(String sql, String[] columns) throws SQLException {
        List<Map<String, Object>> list = new ArrayList<>();
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                for (String col : columns) {
                    row.put(col, rs.getObject(col));
                }
                list.add(row);
            }
        }
        return list;
    }

    private int scalarCount(String sql) throws SQLException {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private double scalarDecimal(String sql) throws SQLException {
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }
}
