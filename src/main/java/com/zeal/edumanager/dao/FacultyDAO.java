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

import com.zeal.edumanager.model.Faculty;
import com.zeal.edumanager.util.DBConnection;

/**
 * FacultyDAO
 * -----------------------------------------------------------------------
 * Data Access Object for the {@code faculty} table. Handles all SQL for
 * Faculty Management: create, read (single/paged/searched), update,
 * delete, plus a dropdown-lookup helper reused by
 * {@code BatchDAO} for the batch form's Faculty select.
 * <p>
 * All queries use {@link PreparedStatement} with bound parameters.
 * -----------------------------------------------------------------------
 */
public class FacultyDAO {

    private static final String BASE_SELECT =
            "SELECT faculty_id, full_name, email, phone, qualification, specialization, "
          + "joining_date, status, created_at FROM faculty ";

    /**
     * Inserts a new faculty member.
     *
     * @param faculty the Faculty to persist (facultyId is ignored)
     * @return the generated faculty_id of the new row
     * @throws SQLException if a database access error occurs
     */
    public int create(Faculty faculty) throws SQLException {
        String sql = "INSERT INTO faculty (full_name, email, phone, qualification, specialization, "
                   + "joining_date, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindFacultyFields(ps, faculty);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating faculty failed, no generated ID obtained.");
    }

    /**
     * Updates an existing faculty member identified by facultyId.
     *
     * @param faculty the Faculty with updated field values
     * @throws SQLException if a database access error occurs
     */
    public void update(Faculty faculty) throws SQLException {
        String sql = "UPDATE faculty SET full_name = ?, email = ?, phone = ?, qualification = ?, "
                   + "specialization = ?, joining_date = ?, status = ? WHERE faculty_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int nextIndex = bindFacultyFields(ps, faculty);
            ps.setInt(nextIndex, faculty.getFacultyId());
            ps.executeUpdate();
        }
    }

    /**
     * Deletes a faculty member by ID.
     *
     * @param facultyId the ID of the faculty member to delete
     * @throws SQLException if a database access error occurs (e.g. a
     *         foreign key violation because a batch still references
     *         this faculty member)
     */
    public void delete(int facultyId) throws SQLException {
        String sql = "DELETE FROM faculty WHERE faculty_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, facultyId);
            ps.executeUpdate();
        }
    }

    /**
     * Finds a single faculty member by ID.
     *
     * @param facultyId the ID to search for
     * @return an {@link Optional} containing the Faculty, or empty if
     *         no such faculty member exists
     * @throws SQLException if a database access error occurs
     */
    public Optional<Faculty> findById(int facultyId) throws SQLException {
        String sql = BASE_SELECT + "WHERE faculty_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, facultyId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves one page of faculty members, newest first.
     *
     * @param offset the zero-based row offset
     * @param limit  the maximum number of rows to return
     * @return the list of faculty members on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Faculty> findPage(int offset, int limit) throws SQLException {
        String sql = BASE_SELECT + "ORDER BY faculty_id DESC LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ps.setInt(2, offset);
            return mapRows(ps);
        }
    }

    /**
     * Counts all faculty members.
     *
     * @return the total number of faculty members
     * @throws SQLException if a database access error occurs
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM faculty";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Retrieves one page of faculty members whose name, email, or phone
     * matches the given search keyword, newest first.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @param offset  the zero-based row offset
     * @param limit   the maximum number of rows to return
     * @return the list of matching faculty members on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Faculty> searchPage(String keyword, int offset, int limit) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE full_name LIKE ? OR email LIKE ? OR phone LIKE ? "
                + "ORDER BY faculty_id DESC LIMIT ? OFFSET ?";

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
     * Counts faculty members whose name, email, or phone matches the
     * given search keyword.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @return the number of matching faculty members
     * @throws SQLException if a database access error occurs
     */
    public int countSearch(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM faculty WHERE full_name LIKE ? OR email LIKE ? OR phone LIKE ?";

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
     * Retrieves all active faculty members as an ID-to-name map, ordered
     * by name. Reused by {@code BatchDAO} to populate the batch form's
     * Faculty dropdown.
     *
     * @return a map of faculty_id to full_name, insertion-ordered by name
     * @throws SQLException if a database access error occurs
     */
    public Map<Integer, String> findAllActiveOptions() throws SQLException {
        String sql = "SELECT faculty_id, full_name FROM faculty WHERE status = 'ACTIVE' ORDER BY full_name";

        Map<Integer, String> options = new LinkedHashMap<>();

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                options.put(rs.getInt("faculty_id"), rs.getString("full_name"));
            }
        }
        return options;
    }

    /**
     * Binds the common faculty fields (all columns except facultyId)
     * onto a PreparedStatement in column order, starting at parameter
     * index 1.
     *
     * @param ps      the PreparedStatement to bind onto
     * @param faculty the Faculty whose fields are being bound
     * @return the next unused parameter index
     * @throws SQLException if a column cannot be bound
     */
    private int bindFacultyFields(PreparedStatement ps, Faculty faculty) throws SQLException {
        ps.setString(1, faculty.getFullName());
        ps.setString(2, faculty.getEmail());
        ps.setString(3, faculty.getPhone());
        ps.setString(4, faculty.getQualification());
        ps.setString(5, faculty.getSpecialization());
        ps.setDate(6, Date.valueOf(faculty.getJoiningDate()));
        ps.setString(7, faculty.getStatus());
        return 8;
    }

    /**
     * Maps all rows of a query's ResultSet to a list of Faculty objects.
     *
     * @param ps the PreparedStatement to execute
     * @return the list of mapped faculty members
     * @throws SQLException if a database access error occurs
     */
    private List<Faculty> mapRows(PreparedStatement ps) throws SQLException {
        List<Faculty> facultyList = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                facultyList.add(mapRow(rs));
            }
        }
        return facultyList;
    }

    /**
     * Maps the current row of a ResultSet to a Faculty object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return a populated Faculty instance
     * @throws SQLException if a column cannot be read
     */
    private Faculty mapRow(ResultSet rs) throws SQLException {
        Faculty faculty = new Faculty();
        faculty.setFacultyId(rs.getInt("faculty_id"));
        faculty.setFullName(rs.getString("full_name"));
        faculty.setEmail(rs.getString("email"));
        faculty.setPhone(rs.getString("phone"));
        faculty.setQualification(rs.getString("qualification"));
        faculty.setSpecialization(rs.getString("specialization"));

        Date joiningDate = rs.getDate("joining_date");
        if (joiningDate != null) {
            faculty.setJoiningDate(joiningDate.toLocalDate());
        }

        faculty.setStatus(rs.getString("status"));
        faculty.setCreatedAt(rs.getTimestamp("created_at"));
        return faculty;
    }
}
