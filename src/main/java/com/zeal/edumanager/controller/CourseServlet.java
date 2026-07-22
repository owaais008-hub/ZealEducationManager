package com.zeal.edumanager.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.zeal.edumanager.dao.CourseDAO;
import com.zeal.edumanager.model.Course;
import com.zeal.edumanager.util.PaginationUtil;
import com.zeal.edumanager.util.ValidationUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * CourseServlet
 * -----------------------------------------------------------------------
 * URL: /courses
 * <p>
 * Controller for the Course Management module. Routes on the "action"
 * request parameter, mirroring {@link CandidateServlet}:
 * <ul>
 *   <li>GET  action=list (default) - paginated, optionally searched, listing</li>
 *   <li>GET  action=new            - blank create form</li>
 *   <li>GET  action=edit&amp;id=N       - pre-populated edit form</li>
 *   <li>POST action=create         - validates and inserts a new course</li>
 *   <li>POST action=update         - validates and updates an existing course</li>
 *   <li>POST action=delete&amp;id=N     - deletes a course</li>
 * </ul>
 * -----------------------------------------------------------------------
 */
@WebServlet("/courses")
public class CourseServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String LIST_VIEW = "/WEB-INF/views/courses/course-list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/courses/course-form.jsp";

    private final CourseDAO courseDAO = new CourseDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            switch (action) {
                case "new":
                    showForm(request, response, null);
                    break;
                case "edit":
                    showForm(request, response, parseId(request.getParameter("id")));
                    break;
                default:
                    showList(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in CourseServlet", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (action == null) {
            action = "";
        }

        try {
            switch (action) {
                case "create":
                    saveCourse(request, response, false);
                    break;
                case "update":
                    saveCourse(request, response, true);
                    break;
                case "delete":
                    courseDAO.delete(parseId(request.getParameter("id")));
                    response.sendRedirect(request.getContextPath() + "/courses");
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/courses");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in CourseServlet", e);
        }
    }

    /**
     * Displays a paginated, optionally search-filtered list of courses.
     *
     * @param request  the HTTP request; reads "page" and "search" parameters
     * @param response the HTTP response
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {

        String keyword = request.getParameter("search");
        boolean isSearch = keyword != null && !keyword.trim().isEmpty();

        int page = PaginationUtil.parsePage(request.getParameter("page"));
        int offset = PaginationUtil.getOffset(page, PaginationUtil.DEFAULT_PAGE_SIZE);

        List<Course> courses;
        int totalRecords;

        if (isSearch) {
            courses = courseDAO.searchPage(keyword.trim(), offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = courseDAO.countSearch(keyword.trim());
        } else {
            courses = courseDAO.findPage(offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = courseDAO.countAll();
        }

        int totalPages = PaginationUtil.getTotalPages(totalRecords, PaginationUtil.DEFAULT_PAGE_SIZE);

        request.setAttribute("courses", courses);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("searchKeyword", keyword);
        request.setAttribute("pageTitle", "Course Management");
        request.setAttribute("activePage", "courses");

        forward(request, response, LIST_VIEW);
    }

    /**
     * Displays the course form: blank for create, pre-populated for edit.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @param courseId the ID of the course to edit, or null to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void showForm(HttpServletRequest request, HttpServletResponse response, Integer courseId)
            throws ServletException, IOException, SQLException {

        Course course;
        if (courseId != null) {
            Optional<Course> existing = courseDAO.findById(courseId);
            if (existing.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/courses");
                return;
            }
            course = existing.get();
            request.setAttribute("pageTitle", "Edit Course");
        } else {
            course = new Course();
            course.setStatus("ACTIVE");
            request.setAttribute("pageTitle", "Add Course");
        }

        request.setAttribute("course", course);
        request.setAttribute("activePage", "courses");

        forward(request, response, FORM_VIEW);
    }

    /**
     * Validates and persists a course (create or update). On validation
     * failure, or on a duplicate course code rejected by the database's
     * unique constraint, redisplays the form with error messages and the
     * submitted values preserved.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param response the HTTP response
     * @param isUpdate true to update an existing course, false to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs unrelated to a duplicate key
     */
    private void saveCourse(HttpServletRequest request, HttpServletResponse response, boolean isUpdate)
            throws ServletException, IOException, SQLException {

        Course course = buildCourseFromRequest(request, isUpdate);
        List<String> errors = validate(course, request.getParameter("fees"));

        if (errors.isEmpty()) {
            try {
                if (isUpdate) {
                    courseDAO.update(course);
                } else {
                    courseDAO.create(course);
                }
                response.sendRedirect(request.getContextPath() + "/courses");
                return;
            } catch (SQLException e) {
                if (isDuplicateKeyError(e)) {
                    errors.add("Course code '" + course.getCourseCode() + "' is already in use.");
                } else {
                    throw e;
                }
            }
        }

        request.setAttribute("errors", errors);
        request.setAttribute("course", course);
        request.setAttribute("pageTitle", isUpdate ? "Edit Course" : "Add Course");
        request.setAttribute("activePage", "courses");
        forward(request, response, FORM_VIEW);
    }

    /**
     * Builds a Course object from the submitted request parameters.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param isUpdate true if this is an update (reads courseId from the form)
     * @return a Course populated from the request
     */
    private Course buildCourseFromRequest(HttpServletRequest request, boolean isUpdate) {
        Course course = new Course();

        if (isUpdate) {
            course.setCourseId(parseId(request.getParameter("courseId")));
        }

        course.setCourseCode(trimOrNull(request.getParameter("courseCode")));
        course.setCourseName(trimOrNull(request.getParameter("courseName")));
        course.setDescription(trimOrNull(request.getParameter("description")));
        course.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "ACTIVE");

        String durationParam = request.getParameter("durationMonths");
        if (durationParam != null && durationParam.matches("\\d+")) {
            course.setDurationMonths(Integer.parseInt(durationParam.trim()));
        }

        String feesParam = request.getParameter("fees");
        if (feesParam != null && !feesParam.trim().isEmpty()) {
            try {
                course.setFees(new BigDecimal(feesParam.trim()));
            } catch (NumberFormatException ignored) {
                // Left null - validate() will report this as an error
            }
        }

        return course;
    }

    /**
     * Validates a Course's fields, collecting all violations.
     *
     * @param course  the Course to validate
     * @param rawFees the raw, unparsed "fees" form parameter
     * @return the list of human-readable validation error messages
     */
    private List<String> validate(Course course, String rawFees) {
        List<String> errors = new ArrayList<>();

        if (!ValidationUtil.isRequired(course.getCourseCode())) {
            errors.add("Course code is required.");
        } else if (!ValidationUtil.isValidLength(course.getCourseCode(), 2, 20)) {
            errors.add("Course code must be between 2 and 20 characters.");
        }

        if (!ValidationUtil.isRequired(course.getCourseName())) {
            errors.add("Course name is required.");
        } else if (!ValidationUtil.isValidLength(course.getCourseName(), 2, 150)) {
            errors.add("Course name must be between 2 and 150 characters.");
        }

        if (course.getDurationMonths() <= 0) {
            errors.add("Duration must be a positive number of months.");
        }

        if (!ValidationUtil.isRequired(rawFees)) {
            errors.add("Fees is required.");
        } else if (course.getFees() == null) {
            errors.add("Fees must be a valid amount.");
        } else if (course.getFees().signum() < 0) {
            errors.add("Fees cannot be negative.");
        }

        if (!ValidationUtil.isRequired(course.getStatus())
                || !List.of("ACTIVE", "INACTIVE").contains(course.getStatus())) {
            errors.add("Please select a valid status.");
        }

        return errors;
    }

    /**
     * Detects whether a SQLException was caused by a unique-constraint
     * violation (e.g. a duplicate course_code), using the SQLState
     * prefix "23" (Integrity Constraint Violation) defined by the SQL
     * standard and honored by MySQL's JDBC driver.
     *
     * @param e the SQLException to inspect
     * @return true if the exception represents a duplicate-key violation
     */
    private boolean isDuplicateKeyError(SQLException e) {
        String sqlState = e.getSQLState();
        return sqlState != null && sqlState.startsWith("23");
    }

    private int parseId(String value) {
        try {
            return value != null ? Integer.parseInt(value.trim()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String trimOrNull(String value) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : null;
    }

    private void forward(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher(view);
        dispatcher.forward(request, response);
    }
}
