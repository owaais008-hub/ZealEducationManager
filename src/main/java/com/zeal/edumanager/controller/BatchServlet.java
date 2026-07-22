package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.zeal.edumanager.dao.BatchDAO;
import com.zeal.edumanager.model.Batch;
import com.zeal.edumanager.util.PaginationUtil;
import com.zeal.edumanager.util.ValidationUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * BatchServlet
 * -----------------------------------------------------------------------
 * URL: /batches
 * <p>
 * Controller for the Batch Management module. Routes on the "action"
 * request parameter, mirroring {@link CandidateServlet}:
 * <ul>
 *   <li>GET  action=list (default) - paginated, optionally searched, listing</li>
 *   <li>GET  action=new            - blank create form</li>
 *   <li>GET  action=edit&amp;id=N       - pre-populated edit form</li>
 *   <li>POST action=create         - validates and inserts a new batch</li>
 *   <li>POST action=update         - validates and updates an existing batch</li>
 *   <li>POST action=delete&amp;id=N     - deletes a batch</li>
 * </ul>
 * -----------------------------------------------------------------------
 */
@WebServlet("/batches")
public class BatchServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String LIST_VIEW = "/WEB-INF/views/batches/batch-list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/batches/batch-form.jsp";

    private final BatchDAO batchDAO = new BatchDAO();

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
            throw new ServletException("Database error in BatchServlet", e);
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
                    saveBatch(request, response, false);
                    break;
                case "update":
                    saveBatch(request, response, true);
                    break;
                case "delete":
                    batchDAO.delete(parseId(request.getParameter("id")));
                    response.sendRedirect(request.getContextPath() + "/batches");
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/batches");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in BatchServlet", e);
        }
    }

    /**
     * Displays a paginated, optionally search-filtered list of batches.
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

        List<Batch> batches;
        int totalRecords;

        if (isSearch) {
            batches = batchDAO.searchPage(keyword.trim(), offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = batchDAO.countSearch(keyword.trim());
        } else {
            batches = batchDAO.findPage(offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = batchDAO.countAll();
        }

        int totalPages = PaginationUtil.getTotalPages(totalRecords, PaginationUtil.DEFAULT_PAGE_SIZE);

        request.setAttribute("batches", batches);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("searchKeyword", keyword);
        request.setAttribute("pageTitle", "Batch Management");
        request.setAttribute("activePage", "batches");

        forward(request, response, LIST_VIEW);
    }

    /**
     * Displays the batch form: blank for create, pre-populated for edit.
     * Also loads the course and faculty dropdown options.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @param batchId  the ID of the batch to edit, or null to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void showForm(HttpServletRequest request, HttpServletResponse response, Integer batchId)
            throws ServletException, IOException, SQLException {

        Batch batch;
        if (batchId != null) {
            Optional<Batch> existing = batchDAO.findById(batchId);
            if (existing.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/batches");
                return;
            }
            batch = existing.get();
            request.setAttribute("pageTitle", "Edit Batch");
        } else {
            batch = new Batch();
            batch.setStatus("UPCOMING");
            request.setAttribute("pageTitle", "Add Batch");
        }

        request.setAttribute("batch", batch);
        request.setAttribute("courseOptions", batchDAO.findAllCourseOptions());
        request.setAttribute("facultyOptions", batchDAO.findAllFacultyOptions());
        request.setAttribute("activePage", "batches");

        forward(request, response, FORM_VIEW);
    }

    /**
     * Validates and persists a batch (create or update). On validation
     * failure, redisplays the form with error messages and the
     * submitted values preserved.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param response the HTTP response
     * @param isUpdate true to update an existing batch, false to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void saveBatch(HttpServletRequest request, HttpServletResponse response, boolean isUpdate)
            throws ServletException, IOException, SQLException {

        Batch batch = buildBatchFromRequest(request, isUpdate);
        List<String> errors = validate(batch, request.getParameter("startDate"), request.getParameter("endDate"));

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("batch", batch);
            request.setAttribute("courseOptions", batchDAO.findAllCourseOptions());
            request.setAttribute("facultyOptions", batchDAO.findAllFacultyOptions());
            request.setAttribute("pageTitle", isUpdate ? "Edit Batch" : "Add Batch");
            request.setAttribute("activePage", "batches");
            forward(request, response, FORM_VIEW);
            return;
        }

        if (isUpdate) {
            batchDAO.update(batch);
        } else {
            batchDAO.create(batch);
        }

        response.sendRedirect(request.getContextPath() + "/batches");
    }

    /**
     * Builds a Batch object from the submitted request parameters.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param isUpdate true if this is an update (reads batchId from the form)
     * @return a Batch populated from the request
     */
    private Batch buildBatchFromRequest(HttpServletRequest request, boolean isUpdate) {
        Batch batch = new Batch();

        if (isUpdate) {
            batch.setBatchId(parseId(request.getParameter("batchId")));
        }

        batch.setBatchName(trimOrNull(request.getParameter("batchName")));
        batch.setTiming(trimOrNull(request.getParameter("timing")));
        batch.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "UPCOMING");

        String courseIdParam = request.getParameter("courseId");
        if (courseIdParam != null && courseIdParam.matches("\\d+")) {
            batch.setCourseId(Integer.parseInt(courseIdParam.trim()));
        }

        String facultyIdParam = request.getParameter("facultyId");
        if (facultyIdParam != null && facultyIdParam.matches("\\d+")) {
            batch.setFacultyId(Integer.parseInt(facultyIdParam.trim()));
        }

        batch.setStartDate(parseDate(request.getParameter("startDate")));
        batch.setEndDate(parseDate(request.getParameter("endDate")));

        return batch;
    }

    /**
     * Validates a Batch's fields, collecting all violations.
     *
     * @param batch        the Batch to validate
     * @param rawStartDate the raw, unparsed "startDate" form parameter
     * @param rawEndDate   the raw, unparsed "endDate" form parameter
     * @return the list of human-readable validation error messages
     */
    private List<String> validate(Batch batch, String rawStartDate, String rawEndDate) {
        List<String> errors = new ArrayList<>();

        if (!ValidationUtil.isRequired(batch.getBatchName())) {
            errors.add("Batch name is required.");
        } else if (!ValidationUtil.isValidLength(batch.getBatchName(), 2, 100)) {
            errors.add("Batch name must be between 2 and 100 characters.");
        }

        if (batch.getCourseId() <= 0) {
            errors.add("Please select a course.");
        }

        if (batch.getFacultyId() <= 0) {
            errors.add("Please select a faculty member.");
        }

        if (!ValidationUtil.isRequired(rawStartDate)) {
            errors.add("Start date is required.");
        } else if (batch.getStartDate() == null) {
            errors.add("Start date is not a valid date.");
        }

        if (!ValidationUtil.isRequired(rawEndDate)) {
            errors.add("End date is required.");
        } else if (batch.getEndDate() == null) {
            errors.add("End date is not a valid date.");
        }

        if (batch.getStartDate() != null && batch.getEndDate() != null
                && !batch.getEndDate().isAfter(batch.getStartDate())) {
            errors.add("End date must be after the start date.");
        }

        if (!ValidationUtil.isRequired(batch.getTiming())) {
            errors.add("Timing is required (e.g. '9:00 AM - 11:00 AM').");
        } else if (!ValidationUtil.isValidLength(batch.getTiming(), 2, 50)) {
            errors.add("Timing must not exceed 50 characters.");
        }

        if (!ValidationUtil.isRequired(batch.getStatus())
                || !List.of("UPCOMING", "ONGOING", "COMPLETED", "CANCELLED").contains(batch.getStatus())) {
            errors.add("Please select a valid status.");
        }

        return errors;
    }

    private LocalDate parseDate(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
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
