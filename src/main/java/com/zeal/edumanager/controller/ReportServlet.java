package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.zeal.edumanager.dao.ReportDAO;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ReportServlet
 * -----------------------------------------------------------------------
 * URL: /reports
 * Loads all report data from ReportDAO and forwards to reports.jsp.
 * -----------------------------------------------------------------------
 */
@WebServlet("/reports")
public class ReportServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String REPORTS_VIEW = "/WEB-INF/views/reports/reports.jsp";
    private final ReportDAO reportDAO = new ReportDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // Summary header cards
            request.setAttribute("summaryCounts",        reportDAO.getSummaryCounts());
            request.setAttribute("financialSummary",     reportDAO.getFinancialSummary());

            // Student reports
            request.setAttribute("candidatesByMonth",    reportDAO.countCandidatesByMonth());
            request.setAttribute("candidatesByYear",     reportDAO.countCandidatesByYear());
            request.setAttribute("candidatesByCourse",   reportDAO.countCandidatesByCourse());
            request.setAttribute("candidatesByStatus",   reportDAO.countCandidatesByStatus());
            request.setAttribute("candidatesByBatch",    reportDAO.countCandidatesByBatch());
            request.setAttribute("certificateApplicants", reportDAO.countCertificateApplicants());

            // Financial reports
            request.setAttribute("outstandingFeeDetails", reportDAO.getOutstandingFeeDetails());
            request.setAttribute("fineDetails",           reportDAO.getFineDetails());
            request.setAttribute("discountDetails",       reportDAO.getDiscountDetails());

            // Batch reports
            request.setAttribute("batchesByStatus",      reportDAO.countBatchesByStatus());
            request.setAttribute("startingBatches",      reportDAO.getStartingBatches());
            request.setAttribute("endingBatches",        reportDAO.getEndingBatches());
            request.setAttribute("studentsPerBatch",     reportDAO.getStudentsPerBatch());

            // Exam reports
            request.setAttribute("examResultsByStatus",  reportDAO.countExamResultsByStatus());
            request.setAttribute("examResultDetails",    reportDAO.getExamResultDetails());

            // Enquiry
            request.setAttribute("enquiriesByStatus",    reportDAO.countEnquiriesByStatus());

        } catch (SQLException e) {
            throw new ServletException("Database error in ReportServlet", e);
        }

        request.setAttribute("pageTitle", "Reports");
        request.setAttribute("activePage", "reports");

        RequestDispatcher dispatcher = request.getRequestDispatcher(REPORTS_VIEW);
        dispatcher.forward(request, response);
    }
}
