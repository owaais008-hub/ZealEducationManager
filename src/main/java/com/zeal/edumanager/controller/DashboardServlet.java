package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.zeal.edumanager.dao.CandidateDAO;
import com.zeal.edumanager.dao.FacultyDAO;
import com.zeal.edumanager.dao.BatchDAO;
import com.zeal.edumanager.dao.EnquiryDAO;
import com.zeal.edumanager.dao.ReportDAO;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String DASHBOARD_VIEW = "/WEB-INF/views/dashboard.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setAttribute("pageTitle", "Dashboard");
        request.setAttribute("activePage", "dashboard");

        CandidateDAO candidateDAO = new CandidateDAO();
        FacultyDAO   facultyDAO   = new FacultyDAO();
        BatchDAO     batchDAO     = new BatchDAO();
        EnquiryDAO   enquiryDAO   = new EnquiryDAO();
        ReportDAO    reportDAO    = new ReportDAO();

        try {
            // Basic counts
            request.setAttribute("totalCandidates", candidateDAO.countAll());
            request.setAttribute("activeFaculty",   facultyDAO.countAll());
            request.setAttribute("ongoingBatches",  batchDAO.countAll());
            request.setAttribute("newEnquiries",    enquiryDAO.countAll());

            // Financial summary for dashboard
            request.setAttribute("financialSummary", reportDAO.getFinancialSummary());

            // Candidates by status for mini chart
            request.setAttribute("candidatesByStatus", reportDAO.countCandidatesByStatus());

            // Batches by status
            request.setAttribute("batchesByStatus", reportDAO.countBatchesByStatus());

            // Certificate applicants count
            request.setAttribute("certificateApplicants", reportDAO.countCertificateApplicants());

        } catch (SQLException e) {
            e.printStackTrace();
        }

        RequestDispatcher dispatcher = request.getRequestDispatcher(DASHBOARD_VIEW);
        dispatcher.forward(request, response);
    }
}
