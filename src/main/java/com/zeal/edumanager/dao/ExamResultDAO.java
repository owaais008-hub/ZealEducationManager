package com.zeal.edumanager.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.zeal.edumanager.model.ExamResult;
import com.zeal.edumanager.util.DBConnection;

/**
 * ExamResultDAO
 * -----------------------------------------------------------------------
 * Data Access Object for the {@code exam_results} table. Supports
 * bulk-upsert of marks for a complete exam (insert or update per
 * candidate), plus fetching results for display and reports.
 * -----------------------------------------------------------------------
 */
public class ExamResultDAO {

    /**
     * Retrieves all results for a given exam, joined with candidate names.
     *
     * @param examId the exam whose results to load
     * @return list of ExamResult (one per candidate in the batch)
     * @throws SQLException if a database access error occurs
     */
    public List<ExamResult> findByExam(int examId) throws SQLException {
        // Return all candidates in the exam's batch, left-joined so
        // candidates without results still appear (marks = 0).
        String sql =
            "SELECT c.candidate_id, c.full_name AS candidate_name, " +
            "e.exam_id, e.exam_name, e.total_marks, e.passing_marks, " +
            "COALESCE(r.result_id, 0) AS result_id, " +
            "COALESCE(r.marks_obtained, 0) AS marks_obtained, " +
            "r.result_status, r.remarks " +
            "FROM exams e " +
            "JOIN candidates c ON c.batch_id = e.batch_id " +
            "LEFT JOIN exam_results r ON r.exam_id = e.exam_id AND r.candidate_id = c.candidate_id " +
            "WHERE e.exam_id = ? " +
            "ORDER BY c.full_name";

        List<ExamResult> results = new ArrayList<>();
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ExamResult result = new ExamResult();
                    result.setResultId(rs.getInt("result_id"));
                    result.setExamId(rs.getInt("exam_id"));
                    result.setCandidateId(rs.getInt("candidate_id"));
                    result.setCandidateName(rs.getString("candidate_name"));
                    result.setExamName(rs.getString("exam_name"));
                    result.setTotalMarks(rs.getInt("total_marks"));
                    result.setPassingMarks(rs.getInt("passing_marks"));
                    result.setMarksObtained(rs.getInt("marks_obtained"));
                    result.setResultStatus(rs.getString("result_status"));
                    result.setRemarks(rs.getString("remarks"));
                    results.add(result);
                }
            }
        }
        return results;
    }

    /**
     * Bulk-saves (INSERT ... ON DUPLICATE KEY UPDATE) results for one exam.
     * Automatically computes PASS or FAIL based on passing marks.
     *
     * @param examId      the exam being saved
     * @param results     list of ExamResult objects with candidateId + marksObtained + remarks
     * @param passingMarks the exam's passing threshold
     * @throws SQLException if a database access error occurs
     */
    public void saveResults(int examId, List<ExamResult> results, int passingMarks) throws SQLException {
        String sql =
            "INSERT INTO exam_results (exam_id, candidate_id, marks_obtained, result_status, remarks) " +
            "VALUES (?, ?, ?, ?, ?) " +
            "ON DUPLICATE KEY UPDATE " +
            "marks_obtained = VALUES(marks_obtained), " +
            "result_status  = VALUES(result_status), " +
            "remarks        = VALUES(remarks)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (ExamResult r : results) {
                String status = r.getMarksObtained() >= passingMarks ? "PASS" : "FAIL";
                ps.setInt(1, examId);
                ps.setInt(2, r.getCandidateId());
                ps.setInt(3, r.getMarksObtained());
                ps.setString(4, status);
                ps.setString(5, r.getRemarks());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /**
     * Checks if results already exist for a given exam.
     *
     * @param examId the exam to check
     * @return true if at least one result row exists
     * @throws SQLException if a database access error occurs
     */
    public boolean hasResults(int examId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM exam_results WHERE exam_id = ?";
        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, examId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
