package com.zeal.edumanager.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.zeal.edumanager.model.Exam;
import com.zeal.edumanager.util.DBConnection;

/**
 * ExamDAO
 * -----------------------------------------------------------------------
 * Data Access Object for the {@code exams} table. Handles all SQL for
 * Exam Management: create, read (single/paged/searched), update, delete.
 * <p>
 * The Batch dropdown for the exam form is delegated to
 * {@link BatchDAO#findAllOpenOptions()} rather than duplicating that
 * query here.
 * <p>
 * All queries use {@link PreparedStatement} with bound parameters.
 * -----------------------------------------------------------------------
 */
public class ExamDAO {

    private static final String BASE_SELECT =
            "SELECT e.exam_id, e.exam_name, e.batch_id, b.batch_name, e.exam_date, "
          + "e.total_marks, e.passing_marks, e.status, e.created_at "
          + "FROM exams e JOIN batches b ON e.batch_id = b.batch_id ";

    private final BatchDAO batchDAO = new BatchDAO();

    /**
     * Inserts a new exam.
     *
     * @param exam the Exam to persist (examId is ignored)
     * @return the generated exam_id of the new row
     * @throws SQLException if a database access error occurs
     */
    public int create(Exam exam) throws SQLException {
        String sql = "INSERT INTO exams (exam_name, batch_id, exam_date, total_marks, passing_marks, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindExamFields(ps, exam);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating exam failed, no generated ID obtained.");
    }

    /**
     * Updates an existing exam identified by examId.
     *
     * @param exam the Exam with updated field values
     * @throws SQLException if a database access error occurs
     */
    public void update(Exam exam) throws SQLException {
        String sql = "UPDATE exams SET exam_name = ?, batch_id = ?, exam_date = ?, total_marks = ?, "
                   + "passing_marks = ?, status = ? WHERE exam_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int nextIndex = bindExamFields(ps, exam);
            ps.setInt(nextIndex, exam.getExamId());
            ps.executeUpdate();
        }
    }

    /**
     * Deletes an exam by ID. Any {@code exam_results} rows referencing
     * this exam are removed automatically via the schema's
     * {@code ON DELETE CASCADE} constraint.
     *
     * @param examId the ID of the exam to delete
     * @throws SQLException if a database access error occurs
     */
    public void delete(int examId) throws SQLException {
        String sql = "DELETE FROM exams WHERE exam_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);
            ps.executeUpdate();
        }
    }

    /**
     * Finds a single exam by ID, including the joined batch name.
     *
     * @param examId the ID to search for
     * @return an {@link Optional} containing the Exam, or empty if no
     *         such exam exists
     * @throws SQLException if a database access error occurs
     */
    public Optional<Exam> findById(int examId) throws SQLException {
        String sql = BASE_SELECT + "WHERE e.exam_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, examId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves one page of exams, newest first.
     *
     * @param offset the zero-based row offset
     * @param limit  the maximum number of rows to return
     * @return the list of exams on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Exam> findPage(int offset, int limit) throws SQLException {
        String sql = BASE_SELECT + "ORDER BY e.exam_id DESC LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ps.setInt(2, offset);
            return mapRows(ps);
        }
    }

    /**
     * Counts all exams.
     *
     * @return the total number of exams
     * @throws SQLException if a database access error occurs
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM exams";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Retrieves one page of exams whose name matches the given search
     * keyword, newest first.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @param offset  the zero-based row offset
     * @param limit   the maximum number of rows to return
     * @return the list of matching exams on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Exam> searchPage(String keyword, int offset, int limit) throws SQLException {
        String sql = BASE_SELECT + "WHERE e.exam_name LIKE ? ORDER BY e.exam_id DESC LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setInt(2, limit);
            ps.setInt(3, offset);
            return mapRows(ps);
        }
    }

    /**
     * Counts exams whose name matches the given search keyword.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @return the number of matching exams
     * @throws SQLException if a database access error occurs
     */
    public int countSearch(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM exams WHERE exam_name LIKE ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Retrieves all upcoming/ongoing batches for the exam form's Batch
     * dropdown. Delegates to {@link BatchDAO} rather than duplicating
     * the query.
     *
     * @return a map of batch_id to batch_name
     * @throws SQLException if a database access error occurs
     */
    public Map<Integer, String> findAllBatchOptions() throws SQLException {
        return batchDAO.findAllOpenOptions();
    }

    /**
     * Binds the common exam fields (all columns except examId) onto a
     * PreparedStatement in column order, starting at parameter index 1.
     *
     * @param ps   the PreparedStatement to bind onto
     * @param exam the Exam whose fields are being bound
     * @return the next unused parameter index
     * @throws SQLException if a column cannot be bound
     */
    private int bindExamFields(PreparedStatement ps, Exam exam) throws SQLException {
        ps.setString(1, exam.getExamName());
        ps.setInt(2, exam.getBatchId());
        ps.setDate(3, Date.valueOf(exam.getExamDate()));
        ps.setInt(4, exam.getTotalMarks());
        ps.setInt(5, exam.getPassingMarks());
        ps.setString(6, exam.getStatus());
        return 7;
    }

    /**
     * Maps all rows of a query's ResultSet to a list of Exam objects.
     *
     * @param ps the PreparedStatement to execute
     * @return the list of mapped exams
     * @throws SQLException if a database access error occurs
     */
    private List<Exam> mapRows(PreparedStatement ps) throws SQLException {
        List<Exam> exams = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                exams.add(mapRow(rs));
            }
        }
        return exams;
    }

    /**
     * Maps the current row of a ResultSet (from BASE_SELECT) to an Exam
     * object, including the joined batch name.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return a populated Exam instance
     * @throws SQLException if a column cannot be read
     */
    private Exam mapRow(ResultSet rs) throws SQLException {
        Exam exam = new Exam();
        exam.setExamId(rs.getInt("exam_id"));
        exam.setExamName(rs.getString("exam_name"));
        exam.setBatchId(rs.getInt("batch_id"));
        exam.setBatchName(rs.getString("batch_name"));

        Date examDate = rs.getDate("exam_date");
        if (examDate != null) {
            exam.setExamDate(examDate.toLocalDate());
        }

        exam.setTotalMarks(rs.getInt("total_marks"));
        exam.setPassingMarks(rs.getInt("passing_marks"));
        exam.setStatus(rs.getString("status"));
        exam.setCreatedAt(rs.getTimestamp("created_at"));
        return exam;
    }
}
