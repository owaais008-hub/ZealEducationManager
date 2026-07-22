package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.zeal.edumanager.dao.CandidateDAO;
import com.zeal.edumanager.model.Candidate;
import com.zeal.edumanager.util.PaginationUtil;
import com.zeal.edumanager.util.ValidationUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * CandidateServlet
 * -----------------------------------------------------------------------
 * URL: /candidates
 * <p>
 * Controller for the entire Candidate Management module. Routes on the
 * "action" request parameter:
 * <ul>
 *   <li>GET  action=list (default) - paginated, optionally searched, listing</li>
 *   <li>GET  action=new            - blank create form</li>
 *   <li>GET  action=edit&amp;id=N       - pre-populated edit form</li>
 *   <li>POST action=create         - validates and inserts a new candidate</li>
 *   <li>POST action=update         - validates and updates an existing candidate</li>
 *   <li>POST action=delete&amp;id=N     - deletes a candidate</li>
 * </ul>
 * All persistence goes through {@link CandidateDAO}; all field-level
 * validation goes through {@link ValidationUtil} or the local
 * {@link #validate(Candidate)} helper.
 * -----------------------------------------------------------------------
 */
@WebServlet("/candidates")
public class CandidateServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String LIST_VIEW = "/WEB-INF/views/candidates/candidate-list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/candidates/candidate-form.jsp";

    private final CandidateDAO candidateDAO = new CandidateDAO();

    /**
     * Routes GET requests to the list, new-form, or edit-form handler
     * based on the "action" parameter.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException if a view forward fails
     * @throws IOException      if an I/O error occurs
     */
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
            throw new ServletException("Database error in CandidateServlet", e);
        }
    }

    /**
     * Routes POST requests to the create, update, or delete handler
     * based on the "action" parameter.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException if a view forward fails
     * @throws IOException      if an I/O error occurs
     */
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
                    saveCandidate(request, response, false);
                    break;
                case "update":
                    saveCandidate(request, response, true);
                    break;
                case "delete":
                    candidateDAO.delete(parseId(request.getParameter("id")));
                    response.sendRedirect(request.getContextPath() + "/candidates");
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/candidates");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in CandidateServlet", e);
        }
    }

    /**
     * Displays a paginated, optionally search-filtered list of candidates.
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

        List<Candidate> candidates;
        int totalRecords;

        if (isSearch) {
            candidates = candidateDAO.searchPage(keyword.trim(), offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = candidateDAO.countSearch(keyword.trim());
        } else {
            candidates = candidateDAO.findPage(offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = candidateDAO.countAll();
        }

        int totalPages = PaginationUtil.getTotalPages(totalRecords, PaginationUtil.DEFAULT_PAGE_SIZE);

        request.setAttribute("candidates", candidates);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("searchKeyword", keyword);
        request.setAttribute("pageTitle", "Candidate Management");
        request.setAttribute("activePage", "candidates");

        forward(request, response, LIST_VIEW);
    }

    /**
     * Displays the candidate form: blank for create, pre-populated for
     * edit. Also loads the course and batch dropdown options.
     *
     * @param request    the HTTP request
     * @param response   the HTTP response
     * @param candidateId the ID of the candidate to edit, or null to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void showForm(HttpServletRequest request, HttpServletResponse response, Integer candidateId)
            throws ServletException, IOException, SQLException {

        Candidate candidate;
        if (candidateId != null) {
            Optional<Candidate> existing = candidateDAO.findById(candidateId);
            if (existing.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/candidates");
                return;
            }
            candidate = existing.get();
            request.setAttribute("pageTitle", "Edit Candidate");
        } else {
            candidate = new Candidate();
            candidate.setStatus("ACTIVE");
            request.setAttribute("pageTitle", "Add Candidate");
        }

        request.setAttribute("candidate", candidate);
        request.setAttribute("courseOptions", candidateDAO.findAllCourseOptions());
        request.setAttribute("batchOptions", candidateDAO.findAllBatchOptions());
        request.setAttribute("activePage", "candidates");

        forward(request, response, FORM_VIEW);
    }

    /**
     * Validates and persists a candidate (create or update). On
     * validation failure, redisplays the form with error messages and
     * the submitted values preserved.
     *
     * @param request    the HTTP request containing the submitted form fields
     * @param response   the HTTP response
     * @param isUpdate   true to update an existing candidate, false to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void saveCandidate(HttpServletRequest request, HttpServletResponse response, boolean isUpdate)
            throws ServletException, IOException, SQLException {

        Candidate candidate = buildCandidateFromRequest(request, isUpdate);
        List<String> errors = validate(candidate, request.getParameter("dob"));

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("candidate", candidate);
            request.setAttribute("courseOptions", candidateDAO.findAllCourseOptions());
            request.setAttribute("batchOptions", candidateDAO.findAllBatchOptions());
            request.setAttribute("pageTitle", isUpdate ? "Edit Candidate" : "Add Candidate");
            request.setAttribute("activePage", "candidates");
            forward(request, response, FORM_VIEW);
            return;
        }

        if (isUpdate) {
            candidateDAO.update(candidate);
        } else {
            candidateDAO.create(candidate);
        }

        response.sendRedirect(request.getContextPath() + "/candidates");
    }

    /**
     * Builds a Candidate object from the submitted request parameters.
     * Does not perform validation - {@link #validate(Candidate, String)}
     * handles that separately.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param isUpdate true if this is an update (reads candidateId from the form)
     * @return a Candidate populated from the request
     */
    private Candidate buildCandidateFromRequest(HttpServletRequest request, boolean isUpdate) {
        Candidate candidate = new Candidate();

        if (isUpdate) {
            candidate.setCandidateId(parseId(request.getParameter("candidateId")));
        }

        candidate.setFullName(trimOrNull(request.getParameter("fullName")));
        candidate.setEmail(trimOrNull(request.getParameter("email")));
        candidate.setPhone(trimOrNull(request.getParameter("phone")));
        candidate.setGender(request.getParameter("gender"));
        candidate.setAddress(trimOrNull(request.getParameter("address")));
        candidate.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "ACTIVE");

        String dobParam = request.getParameter("dob");
        if (dobParam != null && !dobParam.trim().isEmpty()) {
            try {
                candidate.setDob(LocalDate.parse(dobParam.trim()));
            } catch (DateTimeParseException ignored) {
                // Left null - validate() will report this as an error
            }
        }

        String courseIdParam = request.getParameter("courseId");
        if (courseIdParam != null && ValidationUtil.isRequired(courseIdParam)) {
            try {
                candidate.setCourseId(Integer.parseInt(courseIdParam.trim()));
            } catch (NumberFormatException ignored) {
                candidate.setCourseId(0);
            }
        }

        String batchIdParam = request.getParameter("batchId");
        if (batchIdParam != null && !batchIdParam.trim().isEmpty()) {
            try {
                candidate.setBatchId(Integer.parseInt(batchIdParam.trim()));
            } catch (NumberFormatException ignored) {
                candidate.setBatchId(null);
            }
        }

        try {
            String outstandingFee = request.getParameter("outstandingFee");
            candidate.setOutstandingFee(outstandingFee != null && !outstandingFee.isEmpty() ? Double.parseDouble(outstandingFee) : 0.0);
        } catch (NumberFormatException ignored) {}

        try {
            String installmentsPaid = request.getParameter("installmentsPaid");
            candidate.setInstallmentsPaid(installmentsPaid != null && !installmentsPaid.isEmpty() ? Integer.parseInt(installmentsPaid) : 0);
        } catch (NumberFormatException ignored) {}

        try {
            String discountGiven = request.getParameter("discountGiven");
            candidate.setDiscountGiven(discountGiven != null && !discountGiven.isEmpty() ? Double.parseDouble(discountGiven) : 0.0);
        } catch (NumberFormatException ignored) {}

        candidate.setFineDetails(trimOrNull(request.getParameter("fineDetails")));
        candidate.setPaymentMode(trimOrNull(request.getParameter("paymentMode")));
        candidate.setMaterialIssued(trimOrNull(request.getParameter("materialIssued")));
        candidate.setAppliedForCertificate("true".equalsIgnoreCase(request.getParameter("appliedForCertificate")) || "on".equalsIgnoreCase(request.getParameter("appliedForCertificate")));
        candidate.setBreakOfStudent(trimOrNull(request.getParameter("breakOfStudent")));
        try {
            String hoursWorked = request.getParameter("hoursWorked");
            candidate.setHoursWorked(hoursWorked != null && !hoursWorked.isEmpty() ? Integer.parseInt(hoursWorked.trim()) : 0);
        } catch (NumberFormatException ignored) {}
        candidate.setCommentsSuggestions(trimOrNull(request.getParameter("commentsSuggestions")));

        return candidate;
    }

    /**
     * Validates a Candidate's fields, collecting all violations rather
     * than failing on the first one so the form can show every problem
     * at once.
     *
     * @param candidate the Candidate to validate
     * @param rawDob    the raw, unparsed "dob" form parameter, used to
     *                  distinguish "missing" from "malformed" date input
     * @return the list of human-readable validation error messages;
     *         empty if the candidate is valid
     */
    private List<String> validate(Candidate candidate, String rawDob) {
        List<String> errors = new ArrayList<>();

        if (!ValidationUtil.isRequired(candidate.getFullName())) {
            errors.add("Full name is required.");
        } else if (!ValidationUtil.isValidLength(candidate.getFullName(), 2, 100)) {
            errors.add("Full name must be between 2 and 100 characters.");
        }

        if (!ValidationUtil.isValidEmail(candidate.getEmail())) {
            errors.add("A valid email address is required.");
        }

        if (!ValidationUtil.isValidPhone(candidate.getPhone())) {
            errors.add("Phone number must be a valid 11-digit mobile number (e.g. 03001234567).");
        }

        if (!ValidationUtil.isRequired(rawDob)) {
            errors.add("Date of birth is required.");
        } else if (candidate.getDob() == null) {
            errors.add("Date of birth is not a valid date.");
        } else if (!candidate.getDob().isBefore(LocalDate.now())) {
            errors.add("Date of birth must be in the past.");
        }

        if (!ValidationUtil.isRequired(candidate.getGender())
                || !List.of("MALE", "FEMALE", "OTHER").contains(candidate.getGender())) {
            errors.add("Please select a valid gender.");
        }

        if (candidate.getCourseId() <= 0) {
            errors.add("Please select a course.");
        }

        if (!ValidationUtil.isRequired(candidate.getStatus())
                || !List.of("ACTIVE", "COMPLETED", "DROPPED").contains(candidate.getStatus())) {
            errors.add("Please select a valid status.");
        }

        return errors;
    }

    /**
     * Parses a request parameter as an integer ID, returning 0 if it is
     * missing or malformed.
     *
     * @param value the raw ID parameter
     * @return the parsed ID, or 0 if invalid
     */
    private int parseId(String value) {
        try {
            return value != null ? Integer.parseInt(value.trim()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /**
     * Trims a request parameter, converting blank strings to null.
     *
     * @param value the raw parameter value
     * @return the trimmed value, or null if it was null/blank
     */
    private String trimOrNull(String value) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : null;
    }

    /**
     * Forwards the request to the given view.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @param view     the context-relative JSP path
     * @throws ServletException if the forward fails
     * @throws IOException      if an I/O error occurs
     */
    private void forward(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher(view);
        dispatcher.forward(request, response);
    }
}
