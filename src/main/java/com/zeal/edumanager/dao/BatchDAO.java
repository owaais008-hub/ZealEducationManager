package com.zeal.edumanager.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.zeal.edumanager.model.Batch;
import com.zeal.edumanager.util.DBConnection;

/**
 * BatchDAO
 * -----------------------------------------------------------------------
 * Data Access Object for the {@code batches} table. Handles all SQL for
 * Batch Management: create, read (single/paged/searched), update,
 * delete, plus dropdown-lookup helpers reused by {@code ExamDAO} and
 * {@code CandidateServlet}'s form for their Batch selects.
 * <p>
 * Course and Faculty dropdown options are delegated to
 * {@link CourseDAO#findAllActiveOptions()} and
 * {@link FacultyDAO#findAllActiveOptions()} respectively, rather than
 * duplicating those queries here.
 * <p>
 * All queries use {@link PreparedStatement} with bound parameters.
 * -----------------------------------------------------------------------
 */
public class BatchDAO {

    private static final String BASE_SELECT =
            "SELECT b.batch_id, b.batch_name, b.course_id, co.course_name, b.faculty_id, f.full_name AS faculty_name, "
          + "b.start_date, b.end_date, b.timing, b.status, b.created_at "
          + "FROM batches b "
          + "JOIN courses co ON b.course_id = co.course_id "
          + "JOIN faculty f ON b.faculty_id = f.faculty_id ";

    private final CourseDAO courseDAO = new CourseDAO();
    private final FacultyDAO facultyDAO = new FacultyDAO();

    /**
     * Inserts a new batch.
     *
     * @param batch the Batch to persist (batchId is ignored)
     * @return the generated batch_id of the new row
     * @throws SQLException if a database access error occurs
     */
    public int create(Batch batch) throws SQLException {
        String sql = "INSERT INTO batches (batch_name, course_id, faculty_id, start_date, end_date, timing, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindBatchFields(ps, batch);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating batch failed, no generated ID obtained.");
    }

    /**
     * Updates an existing batch identified by batchId.
     *
     * @param batch the Batch with updated field values
     * @throws SQLException if a database access error occurs
     */
    public void update(Batch batch) throws SQLException {
        String sql = "UPDATE batches SET batch_name = ?, course_id = ?, faculty_id = ?, start_date = ?, "
                   + "end_date = ?, timing = ?, status = ? WHERE batch_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int nextIndex = bindBatchFields(ps, batch);
            ps.setInt(nextIndex, batch.getBatchId());
            ps.executeUpdate();
        }
    }

    /**
     * Deletes a batch by ID.
     *
     * @param batchId the ID of the batch to delete
     * @throws SQLException if a database access error occurs (e.g. a
     *         foreign key violation because an exam still references
     *         this batch)
     */
    public void delete(int batchId) throws SQLException {
        String sql = "DELETE FROM batches WHERE batch_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, batchId);
            ps.executeUpdate();
        }
    }

    /**
     * Finds a single batch by ID, including joined course/faculty names.
     *
     * @param batchId the ID to search for
     * @return an {@link Optional} containing the Batch, or empty if no
     *         such batch exists
     * @throws SQLException if a database access error occurs
     */
    public Optional<Batch> findById(int batchId) throws SQLException {
        String sql = BASE_SELECT + "WHERE b.batch_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, batchId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves one page of batches, newest first.
     *
     * @param offset the zero-based row offset
     * @param limit  the maximum number of rows to return
     * @return the list of batches on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Batch> findPage(int offset, int limit) throws SQLException {
        String sql = BASE_SELECT + "ORDER BY b.batch_id DESC LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ps.setInt(2, offset);
            return mapRows(ps);
        }
    }

    /**
     * Counts all batches.
     *
     * @return the total number of batches
     * @throws SQLException if a database access error occurs
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM batches";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Retrieves one page of batches whose name matches the given search
     * keyword, newest first.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @param offset  the zero-based row offset
     * @param limit   the maximum number of rows to return
     * @return the list of matching batches on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Batch> searchPage(String keyword, int offset, int limit) throws SQLException {
        String sql = BASE_SELECT + "WHERE b.batch_name LIKE ? ORDER BY b.batch_id DESC LIMIT ? OFFSET ?";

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
     * Counts batches whose name matches the given search keyword.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @return the number of matching batches
     * @throws SQLException if a database access error occurs
     */
    public int countSearch(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM batches WHERE batch_name LIKE ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + keyword + "%");

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Retrieves all active courses for the batch form's Course dropdown.
     * Delegates to {@link CourseDAO} rather than duplicating the query.
     *
     * @return a map of course_id to course_name
     * @throws SQLException if a database access error occurs
     */
    public Map<Integer, String> findAllCourseOptions() throws SQLException {
        return courseDAO.findAllActiveOptions();
    }

    /**
     * Retrieves all active faculty for the batch form's Faculty dropdown.
     * Delegates to {@link FacultyDAO} rather than duplicating the query.
     *
     * @return a map of faculty_id to full_name
     * @throws SQLException if a database access error occurs
     */
    public Map<Integer, String> findAllFacultyOptions() throws SQLException {
        return facultyDAO.findAllActiveOptions();
    }

    /**
     * Retrieves all upcoming or ongoing batches as an ID-to-name map,
     * ordered by name. Reused by {@code ExamDAO} to populate the exam
     * form's Batch dropdown.
     *
     * @return a map of batch_id to batch_name
     * @throws SQLException if a database access error occurs
     */
    public Map<Integer, String> findAllOpenOptions() throws SQLException {
        String sql = "SELECT batch_id, batch_name FROM batches WHERE status IN ('UPCOMING', 'ONGOING') ORDER BY batch_name";

        Map<Integer, String> options = new LinkedHashMap<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                options.put(rs.getInt("batch_id"), rs.getString("batch_name"));
            }
        }
        return options;
    }

    /**
     * Binds the common batch fields (all columns except batchId) onto a
     * PreparedStatement in column order, starting at parameter index 1.
     *
     * @param ps    the PreparedStatement to bind onto
     * @param batch the Batch whose fields are being bound
     * @return the next unused parameter index
     * @throws SQLException if a column cannot be bound
     */
    private int bindBatchFields(PreparedStatement ps, Batch batch) throws SQLException {
        ps.setString(1, batch.getBatchName());
        ps.setInt(2, batch.getCourseId());
        ps.setInt(3, batch.getFacultyId());
        ps.setDate(4, Date.valueOf(batch.getStartDate()));
        ps.setDate(5, Date.valueOf(batch.getEndDate()));
        ps.setString(6, batch.getTiming());
        ps.setString(7, batch.getStatus());
        return 8;
    }

    /**
     * Maps all rows of a query's ResultSet to a list of Batch objects.
     *
     * @param ps the PreparedStatement to execute
     * @return the list of mapped batches
     * @throws SQLException if a database access error occurs
     */
    private List<Batch> mapRows(PreparedStatement ps) throws SQLException {
        List<Batch> batches = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                batches.add(mapRow(rs));
            }
        }
        return batches;
    }

    /**
     * Maps the current row of a ResultSet (from BASE_SELECT) to a Batch
     * object, including the joined course/faculty names.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return a populated Batch instance
     * @throws SQLException if a column cannot be read
     */
    private Batch mapRow(ResultSet rs) throws SQLException {
        Batch batch = new Batch();
        batch.setBatchId(rs.getInt("batch_id"));
        batch.setBatchName(rs.getString("batch_name"));
        batch.setCourseId(rs.getInt("course_id"));
        batch.setCourseName(rs.getString("course_name"));
        batch.setFacultyId(rs.getInt("faculty_id"));
        batch.setFacultyName(rs.getString("faculty_name"));

        Date startDate = rs.getDate("start_date");
        if (startDate != null) {
            batch.setStartDate(startDate.toLocalDate());
        }

        Date endDate = rs.getDate("end_date");
        if (endDate != null) {
            batch.setEndDate(endDate.toLocalDate());
        }

        batch.setTiming(rs.getString("timing"));
        batch.setStatus(rs.getString("status"));
        batch.setCreatedAt(rs.getTimestamp("created_at"));
        return batch;
    }
}
