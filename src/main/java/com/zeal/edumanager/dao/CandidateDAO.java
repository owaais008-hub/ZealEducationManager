package com.zeal.edumanager.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.Optional;

import com.zeal.edumanager.model.Candidate;
import com.zeal.edumanager.util.DBConnection;

/**
 * CandidateDAO
 * -----------------------------------------------------------------------
 * Data Access Object for the {@code candidates} table. Handles all SQL
 * for Candidate Management: create, read (single/paged/searched),
 * update, delete, plus small dropdown-lookup helpers for the course and
 * batch selects used on the candidate form.
 * <p>
 * All queries use {@link PreparedStatement} with bound parameters.
 * -----------------------------------------------------------------------
 */
public class CandidateDAO {

    private static final String BASE_SELECT =
            "SELECT c.candidate_id, c.full_name, c.email, c.phone, c.dob, c.gender, c.address, "
          + "c.course_id, co.course_name, c.batch_id, b.batch_name, "
          + "c.outstanding_fee, c.installments_paid, c.discount_given, c.fine_details, "
          + "c.payment_mode, c.material_issued, c.applied_for_certificate, c.break_of_student, "
          + "c.status, c.created_at "
          + "FROM candidates c "
          + "JOIN courses co ON c.course_id = co.course_id "
          + "LEFT JOIN batches b ON c.batch_id = b.batch_id ";

    /**
     * Inserts a new candidate.
     *
     * @param candidate the Candidate to persist (candidateId is ignored)
     * @return the generated candidate_id of the new row
     * @throws SQLException if a database access error occurs
     */
    public int create(Candidate candidate) throws SQLException {
        String sql = "INSERT INTO candidates (full_name, email, phone, dob, gender, address, "
                   + "course_id, batch_id, outstanding_fee, installments_paid, discount_given, fine_details, "
                   + "payment_mode, material_issued, applied_for_certificate, break_of_student, "
                   + "hours_worked, comments_suggestions, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindCandidateFields(ps, candidate);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating candidate failed, no generated ID obtained.");
    }

    /**
     * Updates an existing candidate identified by its candidateId.
     *
     * @param candidate the Candidate with updated field values
     * @throws SQLException if a database access error occurs
     */
    public void update(Candidate candidate) throws SQLException {
        String sql = "UPDATE candidates SET full_name = ?, email = ?, phone = ?, dob = ?, "
                   + "gender = ?, address = ?, course_id = ?, batch_id = ?, "
                   + "outstanding_fee = ?, installments_paid = ?, discount_given = ?, fine_details = ?, "
                   + "payment_mode = ?, material_issued = ?, applied_for_certificate = ?, break_of_student = ?, "
                   + "hours_worked = ?, comments_suggestions = ?, status = ? "
                   + "WHERE candidate_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int nextIndex = bindCandidateFields(ps, candidate);
            ps.setInt(nextIndex, candidate.getCandidateId());
            ps.executeUpdate();
        }
    }

    /**
     * Deletes a candidate by ID.
     *
     * @param candidateId the ID of the candidate to delete
     * @throws SQLException if a database access error occurs
     */
    public void delete(int candidateId) throws SQLException {
        String sql = "DELETE FROM candidates WHERE candidate_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, candidateId);
            ps.executeUpdate();
        }
    }

    /**
     * Finds a single candidate by ID, including joined course/batch names.
     *
     * @param candidateId the ID to search for
     * @return an {@link Optional} containing the Candidate, or empty if
     *         no such candidate exists
     * @throws SQLException if a database access error occurs
     */
    public Optional<Candidate> findById(int candidateId) throws SQLException {
        String sql = BASE_SELECT + "WHERE c.candidate_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, candidateId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves one page of candidates, newest first.
     *
     * @param offset the zero-based row offset
     * @param limit  the maximum number of rows to return
     * @return the list of candidates on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Candidate> findPage(int offset, int limit) throws SQLException {
        String sql = BASE_SELECT + "ORDER BY c.candidate_id DESC LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ps.setInt(2, offset);

            return mapRows(ps);
        }
    }

    /**
     * Counts all candidates in the system.
     *
     * @return the total number of candidates
     * @throws SQLException if a database access error occurs
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM candidates";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Retrieves one page of candidates whose name, email, or phone
     * matches the given search keyword, newest first.
     *
     * @param keyword the search keyword (matched with LIKE, case-insensitive)
     * @param offset  the zero-based row offset
     * @param limit   the maximum number of rows to return
     * @return the list of matching candidates on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Candidate> searchPage(String keyword, int offset, int limit) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE c.full_name LIKE ? OR c.email LIKE ? OR c.phone LIKE ? "
                + "ORDER BY c.candidate_id DESC LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setInt(4, limit);
            ps.setInt(5, offset);

            return mapRows(ps);
        }
    }

    /**
     * Counts candidates whose name, email, or phone matches the given
     * search keyword.
     *
     * @param keyword the search keyword (matched with LIKE, case-insensitive)
     * @return the number of matching candidates
     * @throws SQLException if a database access error occurs
     */
    public int countSearch(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM candidates "
                   + "WHERE full_name LIKE ? OR email LIKE ? OR phone LIKE ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Retrieves all active courses as an ID-to-name map, ordered by
     * name, for populating the candidate form's Course dropdown.
     *
     * @return a map of course_id to course_name, insertion-ordered by name
     * @throws SQLException if a database access error occurs
     */
    public Map<Integer, String> findAllCourseOptions() throws SQLException {
        String sql = "SELECT course_id, course_name FROM courses WHERE status = 'ACTIVE' ORDER BY course_name";

        Map<Integer, String> options = new LinkedHashMap<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                options.put(rs.getInt("course_id"), rs.getString("course_name"));
            }
        }
        return options;
    }

    /**
     * Retrieves all upcoming or ongoing batches as an ID-to-label map
     * (label includes the parent course name for clarity), for
     * populating the candidate form's Batch dropdown.
     *
     * @return a map of batch_id to display label, insertion-ordered by name
     * @throws SQLException if a database access error occurs
     */
    public Map<Integer, String> findAllBatchOptions() throws SQLException {
        String sql = "SELECT b.batch_id, b.batch_name, co.course_name FROM batches b "
                   + "JOIN courses co ON b.course_id = co.course_id "
                   + "WHERE b.status IN ('UPCOMING', 'ONGOING') ORDER BY b.batch_name";

        Map<Integer, String> options = new LinkedHashMap<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String label = rs.getString("batch_name") + " (" + rs.getString("course_name") + ")";
                options.put(rs.getInt("batch_id"), label);
            }
        }
        return options;
    }

    /**
     * Binds the common candidate fields (all columns except candidate_id)
     * onto a PreparedStatement in column order, starting at parameter
     * index 1.
     *
     * @param ps        the PreparedStatement to bind onto
     * @param candidate the Candidate whose fields are being bound
     * @return the next unused parameter index (useful for appending a
     *         WHERE clause parameter, as in {@link #update(Candidate)})
     * @throws SQLException if a column cannot be bound
     */
    private int bindCandidateFields(PreparedStatement ps, Candidate candidate) throws SQLException {
        ps.setString(1, candidate.getFullName());
        ps.setString(2, candidate.getEmail());
        ps.setString(3, candidate.getPhone());
        ps.setDate(4, Date.valueOf(candidate.getDob()));
        ps.setString(5, candidate.getGender());
        ps.setString(6, candidate.getAddress());
        ps.setInt(7, candidate.getCourseId());

        if (candidate.getBatchId() != null) {
            ps.setInt(8, candidate.getBatchId());
        } else {
            ps.setNull(8, Types.INTEGER);
        }

        ps.setDouble(9, candidate.getOutstandingFee());
        ps.setInt(10, candidate.getInstallmentsPaid());
        ps.setDouble(11, candidate.getDiscountGiven());
        ps.setString(12, candidate.getFineDetails());
        ps.setString(13, candidate.getPaymentMode());
        ps.setString(14, candidate.getMaterialIssued());
        ps.setBoolean(15, candidate.isAppliedForCertificate());
        ps.setString(16, candidate.getBreakOfStudent());
        ps.setInt(17, candidate.getHoursWorked());
        ps.setString(18, candidate.getCommentsSuggestions());
        ps.setString(19, candidate.getStatus());
        return 20;
    }

    /**
     * Maps all rows of a query's ResultSet to a list of Candidate objects.
     *
     * @param ps the PreparedStatement to execute
     * @return the list of mapped candidates
     * @throws SQLException if a database access error occurs
     */
    private List<Candidate> mapRows(PreparedStatement ps) throws SQLException {
        List<Candidate> candidates = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                candidates.add(mapRow(rs));
            }
        }
        return candidates;
    }

    /**
     * Maps the current row of a ResultSet (from BASE_SELECT) to a
     * Candidate object, including the joined course/batch names.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return a populated Candidate instance
     * @throws SQLException if a column cannot be read
     */
    private Candidate mapRow(ResultSet rs) throws SQLException {
        Candidate candidate = new Candidate();
        candidate.setCandidateId(rs.getInt("candidate_id"));
        candidate.setFullName(rs.getString("full_name"));
        candidate.setEmail(rs.getString("email"));
        candidate.setPhone(rs.getString("phone"));

        Date dob = rs.getDate("dob");
        if (dob != null) {
            candidate.setDob(dob.toLocalDate());
        }

        candidate.setGender(rs.getString("gender"));
        candidate.setAddress(rs.getString("address"));
        candidate.setCourseId(rs.getInt("course_id"));
        candidate.setCourseName(rs.getString("course_name"));

        int batchId = rs.getInt("batch_id");
        if (!rs.wasNull()) {
            candidate.setBatchId(batchId);
            candidate.setBatchName(rs.getString("batch_name"));
        }

        candidate.setStatus(rs.getString("status"));

        candidate.setOutstandingFee(rs.getDouble("outstanding_fee"));
        candidate.setInstallmentsPaid(rs.getInt("installments_paid"));
        candidate.setDiscountGiven(rs.getDouble("discount_given"));
        candidate.setFineDetails(rs.getString("fine_details"));
        candidate.setPaymentMode(rs.getString("payment_mode"));
        candidate.setMaterialIssued(rs.getString("material_issued"));
        candidate.setAppliedForCertificate(rs.getBoolean("applied_for_certificate"));
        candidate.setBreakOfStudent(rs.getString("break_of_student"));
        candidate.setHoursWorked(rs.getInt("hours_worked"));
        candidate.setCommentsSuggestions(rs.getString("comments_suggestions"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        candidate.setCreatedAt(createdAt);

        return candidate;
    }
}
