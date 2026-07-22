package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.zeal.edumanager.dao.ExamDAO;
import com.zeal.edumanager.model.Exam;
import com.zeal.edumanager.util.PaginationUtil;
import com.zeal.edumanager.util.ValidationUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ExamServlet
 * -----------------------------------------------------------------------
 * URL: /exams
 * <p>
 * Controller for the Exam Management module. Routes on the "action"
 * request parameter, mirroring {@link CandidateServlet}:
 * <ul>
 *   <li>GET  action=list (default) - paginated, optionally searched, listing</li>
 *   <li>GET  action=new            - blank create form</li>
 *   <li>GET  action=edit&amp;id=N       - pre-populated edit form</li>
 *   <li>POST action=create         - validates and inserts a new exam</li>
 *   <li>POST action=update         - validates and updates an existing exam</li>
 *   <li>POST action=delete&amp;id=N     - deletes an exam</li>
 * </ul>
 * -----------------------------------------------------------------------
 */
@WebServlet("/exams")
public class ExamServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String LIST_VIEW = "/WEB-INF/views/exams/exam-list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/exams/exam-form.jsp";

    private final ExamDAO examDAO = new ExamDAO();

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
            throw new ServletException("Database error in ExamServlet", e);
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
                    saveExam(request, response, false);
                    break;
                case "update":
                    saveExam(request, response, true);
                    break;
                case "delete":
                    examDAO.delete(parseId(request.getParameter("id")));
                    response.sendRedirect(request.getContextPath() + "/exams");
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/exams");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in ExamServlet", e);
        }
    }

    /**
     * Displays a paginated, optionally search-filtered list of exams.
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

        List<Exam> exams;
        int totalRecords;

        if (isSearch) {
            exams = examDAO.searchPage(keyword.trim(), offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = examDAO.countSearch(keyword.trim());
        } else {
            exams = examDAO.findPage(offset, PaginationUtil.DEFAULT_PAGE_SIZE);
            totalRecords = examDAO.countAll();
        }

        int totalPages = PaginationUtil.getTotalPages(totalRecords, PaginationUtil.DEFAULT_PAGE_SIZE);

        request.setAttribute("exams", exams);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalRecords", totalRecords);
        request.setAttribute("searchKeyword", keyword);
        request.setAttribute("pageTitle", "Exam Management");
        request.setAttribute("activePage", "exams");

        forward(request, response, LIST_VIEW);
    }

    /**
     * Displays the exam form: blank for create, pre-populated for edit.
     * Also loads the batch dropdown options.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @param examId   the ID of the exam to edit, or null to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void showForm(HttpServletRequest request, HttpServletResponse response, Integer examId)
            throws ServletException, IOException, SQLException {

        Exam exam;
        if (examId != null) {
            Optional<Exam> existing = examDAO.findById(examId);
            if (existing.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/exams");
                return;
            }
            exam = existing.get();
            request.setAttribute("pageTitle", "Edit Exam");
        } else {
            exam = new Exam();
            exam.setStatus("SCHEDULED");
            request.setAttribute("pageTitle", "Schedule Exam");
        }

        request.setAttribute("exam", exam);
        request.setAttribute("batchOptions", examDAO.findAllBatchOptions());
        request.setAttribute("activePage", "exams");

        forward(request, response, FORM_VIEW);
    }

    /**
     * Validates and persists an exam (create or update). On validation
     * failure, redisplays the form with error messages and the
     * submitted values preserved.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param response the HTTP response
     * @param isUpdate true to update an existing exam, false to create a new one
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     * @throws SQLException     if a database access error occurs
     */
    private void saveExam(HttpServletRequest request, HttpServletResponse response, boolean isUpdate)
            throws ServletException, IOException, SQLException {

        Exam exam = buildExamFromRequest(request, isUpdate);
        List<String> errors = validate(exam, request.getParameter("examDate"),
                request.getParameter("totalMarks"), request.getParameter("passingMarks"));

        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("exam", exam);
            request.setAttribute("batchOptions", examDAO.findAllBatchOptions());
            request.setAttribute("pageTitle", isUpdate ? "Edit Exam" : "Schedule Exam");
            request.setAttribute("activePage", "exams");
            forward(request, response, FORM_VIEW);
            return;
        }

        if (isUpdate) {
            examDAO.update(exam);
        } else {
            examDAO.create(exam);
        }

        response.sendRedirect(request.getContextPath() + "/exams");
    }

    /**
     * Builds an Exam object from the submitted request parameters.
     *
     * @param request  the HTTP request containing the submitted form fields
     * @param isUpdate true if this is an update (reads examId from the form)
     * @return an Exam populated from the request
     */
    private Exam buildExamFromRequest(HttpServletRequest request, boolean isUpdate) {
        Exam exam = new Exam();

        if (isUpdate) {
            exam.setExamId(parseId(request.getParameter("examId")));
        }

        exam.setExamName(trimOrNull(request.getParameter("examName")));
        exam.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "SCHEDULED");

        String batchIdParam = request.getParameter("batchId");
        if (batchIdParam != null && batchIdParam.matches("\\d+")) {
            exam.setBatchId(Integer.parseInt(batchIdParam.trim()));
        }

        String examDateParam = request.getParameter("examDate");
        if (examDateParam != null && !examDateParam.trim().isEmpty()) {
            try {
                exam.setExamDate(LocalDate.parse(examDateParam.trim()));
            } catch (DateTimeParseException ignored) {
                // Left null - validate() will report this as an error
            }
        }

        String totalMarksParam = request.getParameter("totalMarks");
        if (totalMarksParam != null && totalMarksParam.matches("\\d+")) {
            exam.setTotalMarks(Integer.parseInt(totalMarksParam.trim()));
        }

        String passingMarksParam = request.getParameter("passingMarks");
        if (passingMarksParam != null && passingMarksParam.matches("\\d+")) {
            exam.setPassingMarks(Integer.parseInt(passingMarksParam.trim()));
        }

        return exam;
    }

    /**
     * Validates an Exam's fields, collecting all violations.
     *
     * @param exam             the Exam to validate
     * @param rawExamDate      the raw, unparsed "examDate" form parameter
     * @param rawTotalMarks    the raw, unparsed "totalMarks" form parameter
     * @param rawPassingMarks  the raw, unparsed "passingMarks" form parameter
     * @return the list of human-readable validation error messages
     */
    private List<String> validate(Exam exam, String rawExamDate, String rawTotalMarks, String rawPassingMarks) {
        List<String> errors = new ArrayList<>();

        if (!ValidationUtil.isRequired(exam.getExamName())) {
            errors.add("Exam name is required.");
        } else if (!ValidationUtil.isValidLength(exam.getExamName(), 2, 150)) {
            errors.add("Exam name must be between 2 and 150 characters.");
        }

        if (exam.getBatchId() <= 0) {
            errors.add("Please select a batch.");
        }

        if (!ValidationUtil.isRequired(rawExamDate)) {
            errors.add("Exam date is required.");
        } else if (exam.getExamDate() == null) {
            errors.add("Exam date is not a valid date.");
        }

        if (!ValidationUtil.isRequired(rawTotalMarks)) {
            errors.add("Total marks is required.");
        } else if (exam.getTotalMarks() <= 0) {
            errors.add("Total marks must be a positive number.");
        }

        if (!ValidationUtil.isRequired(rawPassingMarks)) {
            errors.add("Passing marks is required.");
        } else if (exam.getPassingMarks() <= 0) {
            errors.add("Passing marks must be a positive number.");
        }

        if (exam.getTotalMarks() > 0 && exam.getPassingMarks() > 0
                && exam.getPassingMarks() > exam.getTotalMarks()) {
            errors.add("Passing marks cannot exceed total marks.");
        }

        if (!ValidationUtil.isRequired(exam.getStatus())
                || !List.of("SCHEDULED", "COMPLETED", "CANCELLED").contains(exam.getStatus())) {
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
