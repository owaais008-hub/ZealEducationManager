package com.zeal.edumanager.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.zeal.edumanager.model.Enquiry;
import com.zeal.edumanager.util.DBConnection;

/**
 * EnquiryDAO
 * -----------------------------------------------------------------------
 * Data Access Object for the {@code enquiries} table. Handles all SQL
 * for Enquiry Management: create, read (single/paged/searched), update,
 * delete.
 * <p>
 * The Course dropdown for the enquiry form is delegated to
 * {@link CourseDAO#findAllActiveOptions()} rather than duplicating that
 * query here.
 * <p>
 * All queries use {@link PreparedStatement} with bound parameters.
 * -----------------------------------------------------------------------
 */
public class EnquiryDAO {

    private static final String BASE_SELECT =
            "SELECT en.enquiry_id, en.full_name, en.email, en.phone, en.course_interested_id, "
          + "co.course_name, en.message, en.follow_up_date, en.status, en.created_at "
          + "FROM enquiries en LEFT JOIN courses co ON en.course_interested_id = co.course_id ";

    private final CourseDAO courseDAO = new CourseDAO();

    /**
     * Inserts a new enquiry.
     *
     * @param enquiry the Enquiry to persist (enquiryId is ignored)
     * @return the generated enquiry_id of the new row
     * @throws SQLException if a database access error occurs
     */
    public int create(Enquiry enquiry) throws SQLException {
        String sql = "INSERT INTO enquiries (full_name, email, phone, course_interested_id, message, "
                   + "follow_up_date, status) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindEnquiryFields(ps, enquiry);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating enquiry failed, no generated ID obtained.");
    }

    /**
     * Updates an existing enquiry identified by enquiryId.
     *
     * @param enquiry the Enquiry with updated field values
     * @throws SQLException if a database access error occurs
     */
    public void update(Enquiry enquiry) throws SQLException {
        String sql = "UPDATE enquiries SET full_name = ?, email = ?, phone = ?, course_interested_id = ?, "
                   + "message = ?, follow_up_date = ?, status = ? WHERE enquiry_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int nextIndex = bindEnquiryFields(ps, enquiry);
            ps.setInt(nextIndex, enquiry.getEnquiryId());
            ps.executeUpdate();
        }
    }

    /**
     * Deletes an enquiry by ID.
     *
     * @param enquiryId the ID of the enquiry to delete
     * @throws SQLException if a database access error occurs
     */
    public void delete(int enquiryId) throws SQLException {
        String sql = "DELETE FROM enquiries WHERE enquiry_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, enquiryId);
            ps.executeUpdate();
        }
    }

    /**
     * Finds a single enquiry by ID, including the joined course name.
     *
     * @param enquiryId the ID to search for
     * @return an {@link Optional} containing the Enquiry, or empty if no
     *         such enquiry exists
     * @throws SQLException if a database access error occurs
     */
    public Optional<Enquiry> findById(int enquiryId) throws SQLException {
        String sql = BASE_SELECT + "WHERE en.enquiry_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, enquiryId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves one page of enquiries, newest first.
     *
     * @param offset the zero-based row offset
     * @param limit  the maximum number of rows to return
     * @return the list of enquiries on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Enquiry> findPage(int offset, int limit) throws SQLException {
        String sql = BASE_SELECT + "ORDER BY en.enquiry_id DESC LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ps.setInt(2, offset);
            return mapRows(ps);
        }
    }

    /**
     * Counts all enquiries.
     *
     * @return the total number of enquiries
     * @throws SQLException if a database access error occurs
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM enquiries";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Retrieves one page of enquiries whose name, email, or phone
     * matches the given search keyword, newest first.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @param offset  the zero-based row offset
     * @param limit   the maximum number of rows to return
     * @return the list of matching enquiries on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Enquiry> searchPage(String keyword, int offset, int limit) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE en.full_name LIKE ? OR en.email LIKE ? OR en.phone LIKE ? "
                + "ORDER BY en.enquiry_id DESC LIMIT ? OFFSET ?";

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
     * Counts enquiries whose name, email, or phone matches the given
     * search keyword.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @return the number of matching enquiries
     * @throws SQLException if a database access error occurs
     */
    public int countSearch(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM enquiries WHERE full_name LIKE ? OR email LIKE ? OR phone LIKE ?";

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
     * Retrieves all active courses for the enquiry form's "Course
     * Interested" dropdown. Delegates to {@link CourseDAO} rather than
     * duplicating the query.
     *
     * @return a map of course_id to course_name
     * @throws SQLException if a database access error occurs
     */
    public Map<Integer, String> findAllCourseOptions() throws SQLException {
        return courseDAO.findAllActiveOptions();
    }

    /**
     * Binds the common enquiry fields (all columns except enquiryId)
     * onto a PreparedStatement in column order, starting at parameter
     * index 1.
     *
     * @param ps      the PreparedStatement to bind onto
     * @param enquiry the Enquiry whose fields are being bound
     * @return the next unused parameter index
     * @throws SQLException if a column cannot be bound
     */
    private int bindEnquiryFields(PreparedStatement ps, Enquiry enquiry) throws SQLException {
        ps.setString(1, enquiry.getFullName());
        ps.setString(2, enquiry.getEmail());
        ps.setString(3, enquiry.getPhone());

        if (enquiry.getCourseInterestedId() != null) {
            ps.setInt(4, enquiry.getCourseInterestedId());
        } else {
            ps.setNull(4, Types.INTEGER);
        }

        ps.setString(5, enquiry.getMessage());

        if (enquiry.getFollowUpDate() != null) {
            ps.setDate(6, Date.valueOf(enquiry.getFollowUpDate()));
        } else {
            ps.setNull(6, Types.DATE);
        }

        ps.setString(7, enquiry.getStatus());
        return 8;
    }

    /**
     * Maps all rows of a query's ResultSet to a list of Enquiry objects.
     *
     * @param ps the PreparedStatement to execute
     * @return the list of mapped enquiries
     * @throws SQLException if a database access error occurs
     */
    private List<Enquiry> mapRows(PreparedStatement ps) throws SQLException {
        List<Enquiry> enquiries = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                enquiries.add(mapRow(rs));
            }
        }
        return enquiries;
    }

    /**
     * Maps the current row of a ResultSet (from BASE_SELECT) to an
     * Enquiry object, including the joined course name if present.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return a populated Enquiry instance
     * @throws SQLException if a column cannot be read
     */
    private Enquiry mapRow(ResultSet rs) throws SQLException {
        Enquiry enquiry = new Enquiry();
        enquiry.setEnquiryId(rs.getInt("enquiry_id"));
        enquiry.setFullName(rs.getString("full_name"));
        enquiry.setEmail(rs.getString("email"));
        enquiry.setPhone(rs.getString("phone"));

        int courseId = rs.getInt("course_interested_id");
        if (!rs.wasNull()) {
            enquiry.setCourseInterestedId(courseId);
            enquiry.setCourseName(rs.getString("course_name"));
        }

        enquiry.setMessage(rs.getString("message"));

        Date followUpDate = rs.getDate("follow_up_date");
        if (followUpDate != null) {
            enquiry.setFollowUpDate(followUpDate.toLocalDate());
        }

        enquiry.setStatus(rs.getString("status"));
        enquiry.setCreatedAt(rs.getTimestamp("created_at"));
        return enquiry;
    }
}
