package com.zeal.edumanager.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.zeal.edumanager.model.Course;
import com.zeal.edumanager.util.DBConnection;

/**
 * CourseDAO
 * -----------------------------------------------------------------------
 * Data Access Object for the {@code courses} table. Handles all SQL for
 * Course Management: create, read (single/paged/searched), update,
 * delete, plus a dropdown-lookup helper reused by
 * {@code BatchDAO} and {@code EnquiryDAO} for their Course selects.
 * <p>
 * All queries use {@link PreparedStatement} with bound parameters.
 * -----------------------------------------------------------------------
 */
public class CourseDAO {

    private static final String BASE_SELECT =
            "SELECT course_id, course_code, course_name, duration_months, fees, description, "
          + "status, created_at FROM courses ";

    /**
     * Inserts a new course.
     *
     * @param course the Course to persist (courseId is ignored)
     * @return the generated course_id of the new row
     * @throws SQLException if a database access error occurs, including
     *         a duplicate course_code violating the unique constraint
     */
    public int create(Course course) throws SQLException {
        String sql = "INSERT INTO courses (course_code, course_name, duration_months, fees, description, status) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            bindCourseFields(ps, course);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Creating course failed, no generated ID obtained.");
    }

    /**
     * Updates an existing course identified by courseId.
     *
     * @param course the Course with updated field values
     * @throws SQLException if a database access error occurs, including
     *         a duplicate course_code violating the unique constraint
     */
    public void update(Course course) throws SQLException {
        String sql = "UPDATE courses SET course_code = ?, course_name = ?, duration_months = ?, "
                   + "fees = ?, description = ?, status = ? WHERE course_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int nextIndex = bindCourseFields(ps, course);
            ps.setInt(nextIndex, course.getCourseId());
            ps.executeUpdate();
        }
    }

    /**
     * Deletes a course by ID.
     *
     * @param courseId the ID of the course to delete
     * @throws SQLException if a database access error occurs (e.g. a
     *         foreign key violation because a batch or candidate still
     *         references this course)
     */
    public void delete(int courseId) throws SQLException {
        String sql = "DELETE FROM courses WHERE course_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, courseId);
            ps.executeUpdate();
        }
    }

    /**
     * Finds a single course by ID.
     *
     * @param courseId the ID to search for
     * @return an {@link Optional} containing the Course, or empty if no
     *         such course exists
     * @throws SQLException if a database access error occurs
     */
    public Optional<Course> findById(int courseId) throws SQLException {
        String sql = BASE_SELECT + "WHERE course_id = ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, courseId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    /**
     * Retrieves one page of courses, newest first.
     *
     * @param offset the zero-based row offset
     * @param limit  the maximum number of rows to return
     * @return the list of courses on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Course> findPage(int offset, int limit) throws SQLException {
        String sql = BASE_SELECT + "ORDER BY course_id DESC LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);
            ps.setInt(2, offset);
            return mapRows(ps);
        }
    }

    /**
     * Counts all courses.
     *
     * @return the total number of courses
     * @throws SQLException if a database access error occurs
     */
    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM courses";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Retrieves one page of courses whose name or code matches the given
     * search keyword, newest first.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @param offset  the zero-based row offset
     * @param limit   the maximum number of rows to return
     * @return the list of matching courses on this page
     * @throws SQLException if a database access error occurs
     */
    public List<Course> searchPage(String keyword, int offset, int limit) throws SQLException {
        String sql = BASE_SELECT
                + "WHERE course_name LIKE ? OR course_code LIKE ? "
                + "ORDER BY course_id DESC LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setInt(3, limit);
            ps.setInt(4, offset);
            return mapRows(ps);
        }
    }

    /**
     * Counts courses whose name or code matches the given search keyword.
     *
     * @param keyword the search keyword (matched with LIKE)
     * @return the number of matching courses
     * @throws SQLException if a database access error occurs
     */
    public int countSearch(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM courses WHERE course_name LIKE ? OR course_code LIKE ?";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Retrieves all active courses as an ID-to-name map, ordered by
     * name. Reused by {@code BatchDAO} and {@code EnquiryDAO} to
     * populate their Course dropdowns.
     *
     * @return a map of course_id to course_name, insertion-ordered by name
     * @throws SQLException if a database access error occurs
     */
    public Map<Integer, String> findAllActiveOptions() throws SQLException {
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
     * Binds the common course fields (all columns except courseId) onto
     * a PreparedStatement in column order, starting at parameter index 1.
     *
     * @param ps     the PreparedStatement to bind onto
     * @param course the Course whose fields are being bound
     * @return the next unused parameter index
     * @throws SQLException if a column cannot be bound
     */
    private int bindCourseFields(PreparedStatement ps, Course course) throws SQLException {
        ps.setString(1, course.getCourseCode());
        ps.setString(2, course.getCourseName());
        ps.setInt(3, course.getDurationMonths());
        ps.setBigDecimal(4, course.getFees());
        ps.setString(5, course.getDescription());
        ps.setString(6, course.getStatus());
        return 7;
    }

    /**
     * Maps all rows of a query's ResultSet to a list of Course objects.
     *
     * @param ps the PreparedStatement to execute
     * @return the list of mapped courses
     * @throws SQLException if a database access error occurs
     */
    private List<Course> mapRows(PreparedStatement ps) throws SQLException {
        List<Course> courses = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                courses.add(mapRow(rs));
            }
        }
        return courses;
    }

    /**
     * Maps the current row of a ResultSet to a Course object.
     *
     * @param rs the ResultSet positioned at a valid row
     * @return a populated Course instance
     * @throws SQLException if a column cannot be read
     */
    private Course mapRow(ResultSet rs) throws SQLException {
        Course course = new Course();
        course.setCourseId(rs.getInt("course_id"));
        course.setCourseCode(rs.getString("course_code"));
        course.setCourseName(rs.getString("course_name"));
        course.setDurationMonths(rs.getInt("duration_months"));

        BigDecimal fees = rs.getBigDecimal("fees");
        course.setFees(fees);

        course.setDescription(rs.getString("description"));
        course.setStatus(rs.getString("status"));
        course.setCreatedAt(rs.getTimestamp("created_at"));
        return course;
    }
}
