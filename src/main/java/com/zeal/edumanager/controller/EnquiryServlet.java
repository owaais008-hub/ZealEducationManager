package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.zeal.edumanager.dao.EnquiryDAO;
import com.zeal.edumanager.model.Enquiry;
import com.zeal.edumanager.util.PaginationUtil;
import com.zeal.edumanager.util.ValidationUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * EnquiryServlet
 * -----------------------------------------------------------------------
 * URL: /enquiries
 * <p>
 * Controller for the Enquiry Management module. Routes on the "action"
 * request parameter, mirroring {@link CandidateServlet}:
 * <ul>
 *   <li>GET  action=list (default) - paginated, optionally searched, listing</li>
 *   <li>GET  action=new            - blank create form</li>
 *   <li>GET  action=edit&amp;id=N       - pre-populated edit form</li>
 *   <li>POST action=create         - validates and inserts a new enquiry</li>
 *   <li>POST action=update         - validates and updates an existing enquiry</li>
 *   <li>POST action=delete&amp;id=N     - deletes an enquiry</li>
 * </ul>
 * -----------------------------------------------------------------------
 */
@WebServlet("/enquiries")
public class EnquiryServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String LIST_VIEW = "/WEB-INF/views/enquiries/enquiry-list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/enquiries/enquiry-form.jsp";

    private final EnquiryDAO enquiryDAO = new EnquiryDAO();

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
            throw new ServletException("Database error in EnquiryServlet", e);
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
                    saveEnquiry(request, response, false);
                    break;
                case "update":
                    saveEnquiry(request, response, true);
                    break;
                case "delete":
                    enquiryDAO.delete(parseId(request.getParameter("id")));
                    response.sendRedirect(request.getContextPath() + "/enquiries");
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/enquiries");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in EnquiryServlet", e);
        }
    }

    /**
     * Displays a paginated, optionally search-filtered list of enquiries.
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

        List<Enquiry> enquiries;
        int totalRecords;

        if (isSearch) {
            enquiries = enquiryDAO.searchPage(keyword.trim(), offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = enquiryDAO.countSearch(keyword.trim());
        } else {
            enquiries = enquiryDAO.findPage(offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = enquiryDAO.countAll();
        }

        int totalPages = PaginationUtil.getTotalPages(totalRecords, PaginationUtil.DEFAULT_PAGE_SIZE);

        request.setAttribute("enquiries", enquiries);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("searchKeyword", keyword);
        request.setAttribute("pageTitle", "Enquiry Management");
        request.setAttribute("activePage", "enquiries");

        forward(request, response, LIST_VIEW);
    }

    /**
     * Displays the enquiry form: blank for create, pre-populated for edit.
     * Also loads the course dropdown options.
     *
     * @param request   the HTTP request
     * @param response  the HTTP response
     * @param enquiryId the ID of the enquiry to edit, or null to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void showForm(HttpServletRequest request, HttpServletResponse response, Integer enquiryId)
            throws ServletException, IOException, SQLException {

        Enquiry enquiry;
        if (enquiryId != null) {
            Optional<Enquiry> existing = enquiryDAO.findById(enquiryId);
            if (existing.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/enquiries");
                return;
            }
            enquiry = existing.get();
            request.setAttribute("pageTitle", "Edit Enquiry");
        } else {
            enquiry = new Enquiry();
            enquiry.setStatus("NEW");
            request.setAttribute("pageTitle", "Add Enquiry");
        }

        request.setAttribute("enquiry", enquiry);
        request.setAttribute("courseOptions", enquiryDAO.findAllCourseOptions());
        request.setAttribute("activePage", "enquiries");

        forward(request, response, FORM_VIEW);
    }

    /**
     * Validates and persists an enquiry (create or update). On
     * validation failure, redisplays the form with error messages and
     * the submitted values preserved.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param response the HTTP response
     * @param isUpdate true to update an existing enquiry, false to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void saveEnquiry(HttpServletRequest request, HttpServletResponse response, boolean isUpdate)
            throws ServletException, IOException, SQLException {

        Enquiry enquiry = buildEnquiryFromRequest(request, isUpdate);
        List<String> errors = validate(enquiry);

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("enquiry", enquiry);
            request.setAttribute("courseOptions", enquiryDAO.findAllCourseOptions());
            request.setAttribute("pageTitle", isUpdate ? "Edit Enquiry" : "Add Enquiry");
            request.setAttribute("activePage", "enquiries");
            forward(request, response, FORM_VIEW);
            return;
        }

        if (isUpdate) {
            enquiryDAO.update(enquiry);
        } else {
            enquiryDAO.create(enquiry);
        }

        response.sendRedirect(request.getContextPath() + "/enquiries");
    }

    /**
     * Builds an Enquiry object from the submitted request parameters.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param isUpdate true if this is an update (reads enquiryId from the form)
     * @return an Enquiry populated from the request
     */
    private Enquiry buildEnquiryFromRequest(HttpServletRequest request, boolean isUpdate) {
        Enquiry enquiry = new Enquiry();

        if (isUpdate) {
            enquiry.setEnquiryId(parseId(request.getParameter("enquiryId")));
        }

        enquiry.setFullName(trimOrNull(request.getParameter("fullName")));
        enquiry.setEmail(trimOrNull(request.getParameter("email")));
        enquiry.setPhone(trimOrNull(request.getParameter("phone")));
        enquiry.setMessage(trimOrNull(request.getParameter("message")));
        enquiry.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "NEW");

        String courseIdParam = request.getParameter("courseInterestedId");
        if (courseIdParam != null && !courseIdParam.trim().isEmpty()) {
            try {
                enquiry.setCourseInterestedId(Integer.parseInt(courseIdParam.trim()));
            } catch (NumberFormatException ignored) {
                enquiry.setCourseInterestedId(null);
            }
        }

        String followUpDateParam = request.getParameter("followUpDate");
        if (followUpDateParam != null && !followUpDateParam.trim().isEmpty()) {
            try {
                enquiry.setFollowUpDate(LocalDate.parse(followUpDateParam.trim()));
            } catch (DateTimeParseException ignored) {
                // Left null - follow-up date is optional, so no validation error here
            }
        }

        return enquiry;
    }

    /**
     * Validates an Enquiry's fields, collecting all violations. The
     * course and follow-up date are optional per the schema, so they
     * are only checked when present.
     *
     * @param enquiry the Enquiry to validate
     * @return the list of human-readable validation error messages
     */
    private List<String> validate(Enquiry enquiry) {
        List<String> errors = new ArrayList<>();

        if (!ValidationUtil.isRequired(enquiry.getFullName())) {
            errors.add("Full name is required.");
        } else if (!ValidationUtil.isValidLength(enquiry.getFullName(), 2, 100)) {
            errors.add("Full name must be between 2 and 100 characters.");
        }

        if (!ValidationUtil.isValidEmail(enquiry.getEmail())) {
            errors.add("A valid email address is required.");
        }

        if (!ValidationUtil.isValidPhone(enquiry.getPhone())) {
            errors.add("Phone number must be a valid 11-digit mobile number (e.g. 03001234567).");
        }

        if (enquiry.getMessage() != null && !ValidationUtil.isValidLength(enquiry.getMessage(), 1, 1000)) {
            errors.add("Message must not exceed 1000 characters.");
        }

        if (!ValidationUtil.isRequired(enquiry.getStatus())
                || !List.of("NEW", "IN_PROGRESS", "CONVERTED", "CLOSED").contains(enquiry.getStatus())) {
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
