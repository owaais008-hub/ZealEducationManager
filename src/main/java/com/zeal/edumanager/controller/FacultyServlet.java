package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.zeal.edumanager.dao.FacultyDAO;
import com.zeal.edumanager.model.Faculty;
import com.zeal.edumanager.util.PaginationUtil;
import com.zeal.edumanager.util.ValidationUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * FacultyServlet
 * -----------------------------------------------------------------------
 * URL: /faculty
 * <p>
 * Controller for the Faculty Management module. Routes on the "action"
 * request parameter, mirroring {@link CandidateServlet}:
 * <ul>
 *   <li>GET  action=list (default) - paginated, optionally searched, listing</li>
 *   <li>GET  action=new            - blank create form</li>
 *   <li>GET  action=edit&amp;id=N       - pre-populated edit form</li>
 *   <li>POST action=create         - validates and inserts a new faculty member</li>
 *   <li>POST action=update         - validates and updates an existing faculty member</li>
 *   <li>POST action=delete&amp;id=N     - deletes a faculty member</li>
 * </ul>
 * -----------------------------------------------------------------------
 */
@WebServlet("/faculty")
public class FacultyServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String LIST_VIEW = "/WEB-INF/views/faculty/faculty-list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/faculty/faculty-form.jsp";

    private final FacultyDAO facultyDAO = new FacultyDAO();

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
            throw new ServletException("Database error in FacultyServlet", e);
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
                    saveFaculty(request, response, false);
                    break;
                case "update":
                    saveFaculty(request, response, true);
                    break;
                case "delete":
                    facultyDAO.delete(parseId(request.getParameter("id")));
                    response.sendRedirect(request.getContextPath() + "/faculty");
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/faculty");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in FacultyServlet", e);
        }
    }

    /**
     * Displays a paginated, optionally search-filtered list of faculty members.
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

        List<Faculty> facultyList;
        int totalRecords;

        if (isSearch) {
            facultyList = facultyDAO.searchPage(keyword.trim(), offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = facultyDAO.countSearch(keyword.trim());
        } else {
            facultyList = facultyDAO.findPage(offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = facultyDAO.countAll();
        }

        int totalPages = PaginationUtil.getTotalPages(totalRecords, PaginationUtil.DEFAULT_PAGE_SIZE);

        request.setAttribute("facultyList", facultyList);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("searchKeyword", keyword);
        request.setAttribute("pageTitle", "Faculty Management");
        request.setAttribute("activePage", "faculty");

        forward(request, response, LIST_VIEW);
    }

    /**
     * Displays the faculty form: blank for create, pre-populated for edit.
     *
     * @param request   the HTTP request
     * @param response  the HTTP response
     * @param facultyId the ID of the faculty member to edit, or null to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void showForm(HttpServletRequest request, HttpServletResponse response, Integer facultyId)
            throws ServletException, IOException, SQLException {

        Faculty faculty;
        if (facultyId != null) {
            Optional<Faculty> existing = facultyDAO.findById(facultyId);
            if (existing.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/faculty");
                return;
            }
            faculty = existing.get();
            request.setAttribute("pageTitle", "Edit Faculty");
        } else {
            faculty = new Faculty();
            faculty.setStatus("ACTIVE");
            request.setAttribute("pageTitle", "Add Faculty");
        }

        request.setAttribute("faculty", faculty);
        request.setAttribute("activePage", "faculty");

        forward(request, response, FORM_VIEW);
    }

    /**
     * Validates and persists a faculty member (create or update). On
     * validation failure, redisplays the form with error messages and
     * the submitted values preserved.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param response the HTTP response
     * @param isUpdate true to update an existing faculty member, false to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void saveFaculty(HttpServletRequest request, HttpServletResponse response, boolean isUpdate)
            throws ServletException, IOException, SQLException {

        Faculty faculty = buildFacultyFromRequest(request, isUpdate);
        List<String> errors = validate(faculty, request.getParameter("joiningDate"));

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("faculty", faculty);
            request.setAttribute("pageTitle", isUpdate ? "Edit Faculty" : "Add Faculty");
            request.setAttribute("activePage", "faculty");
            forward(request, response, FORM_VIEW);
            return;
        }

        if (isUpdate) {
            facultyDAO.update(faculty);
        } else {
            facultyDAO.create(faculty);
        }

        response.sendRedirect(request.getContextPath() + "/faculty");
    }

    /**
     * Builds a Faculty object from the submitted request parameters.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param isUpdate true if this is an update (reads facultyId from the form)
     * @return a Faculty populated from the request
     */
    private Faculty buildFacultyFromRequest(HttpServletRequest request, boolean isUpdate) {
        Faculty faculty = new Faculty();

        if (isUpdate) {
            faculty.setFacultyId(parseId(request.getParameter("facultyId")));
        }

        faculty.setFullName(trimOrNull(request.getParameter("fullName")));
        faculty.setEmail(trimOrNull(request.getParameter("email")));
        faculty.setPhone(trimOrNull(request.getParameter("phone")));
        faculty.setQualification(trimOrNull(request.getParameter("qualification")));
        faculty.setSpecialization(trimOrNull(request.getParameter("specialization")));
        faculty.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "ACTIVE");

        String joiningDateParam = request.getParameter("joiningDate");
        if (joiningDateParam != null && !joiningDateParam.trim().isEmpty()) {
            try {
                faculty.setJoiningDate(LocalDate.parse(joiningDateParam.trim()));
            } catch (DateTimeParseException ignored) {
                // Left null - validate() will report this as an error
            }
        }

        return faculty;
    }

    /**
     * Validates a Faculty's fields, collecting all violations.
     *
     * @param faculty         the Faculty to validate
     * @param rawJoiningDate  the raw, unparsed "joiningDate" form parameter
     * @return the list of human-readable validation error messages
     */
    private List<String> validate(Faculty faculty, String rawJoiningDate) {
        List<String> errors = new ArrayList<>();

        if (!ValidationUtil.isRequired(faculty.getFullName())) {
            errors.add("Full name is required.");
        } else if (!ValidationUtil.isValidLength(faculty.getFullName(), 2, 100)) {
            errors.add("Full name must be between 2 and 100 characters.");
        }

        if (!ValidationUtil.isValidEmail(faculty.getEmail())) {
            errors.add("A valid email address is required.");
        }

        if (!ValidationUtil.isValidPhone(faculty.getPhone())) {
            errors.add("Phone number must be a valid 11-digit mobile number (e.g. 03001234567).");
        }

        if (!ValidationUtil.isRequired(rawJoiningDate)) {
            errors.add("Joining date is required.");
        } else if (faculty.getJoiningDate() == null) {
            errors.add("Joining date is not a valid date.");
        } else if (faculty.getJoiningDate().isAfter(LocalDate.now())) {
            errors.add("Joining date cannot be in the future.");
        }

        if (faculty.getQualification() != null && !ValidationUtil.isValidLength(faculty.getQualification(), 1, 150)) {
            errors.add("Qualification must not exceed 150 characters.");
        }

        if (faculty.getSpecialization() != null && !ValidationUtil.isValidLength(faculty.getSpecialization(), 1, 150)) {
            errors.add("Specialization must not exceed 150 characters.");
        }

        if (!ValidationUtil.isRequired(faculty.getStatus())
                || !List.of("ACTIVE", "INACTIVE").contains(faculty.getStatus())) {
            errors.add("Please select a valid status.");
        }

        return errors;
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
