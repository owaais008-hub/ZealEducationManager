package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.zeal.edumanager.dao.ExamDAO;
import com.zeal.edumanager.dao.ExamResultDAO;
import com.zeal.edumanager.model.Exam;
import com.zeal.edumanager.model.ExamResult;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ExamResultServlet
 * -----------------------------------------------------------------------
 * URL: /exam-results
 * <p>
 * Handles entering and saving marks for all candidates in an exam.
 * <ul>
 *   <li>GET  ?examId=N  - show all candidates in the exam's batch
 *                         with existing marks pre-filled</li>
 *   <li>POST action=save - bulk-save/update marks for all candidates</li>
 * </ul>
 * -----------------------------------------------------------------------
 */
@WebServlet("/exam-results")
public class ExamResultServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String RESULTS_VIEW = "/WEB-INF/views/exams/exam-results.jsp";

    private final ExamDAO examDAO = new ExamDAO();
    private final ExamResultDAO examResultDAO = new ExamResultDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String examIdParam = request.getParameter("examId");
        int examId = parseId(examIdParam);

        if (examId <= 0) {
            response.sendRedirect(request.getContextPath() + "/exams");
            return;
        }

        try {
            Optional<Exam> examOpt = examDAO.findById(examId);
            if (examOpt.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/exams");
                return;
            }

            Exam exam = examOpt.get();
            List<ExamResult> results = examResultDAO.findByExam(examId);

            request.setAttribute("exam", exam);
            request.setAttribute("results", results);
            request.setAttribute("pageTitle", "Enter Results — " + exam.getExamName());
            request.setAttribute("activePage", "exams");

        } catch (SQLException e) {
            throw new ServletException("Database error in ExamResultServlet", e);
        }

        forward(request, response, RESULTS_VIEW);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");
        if (!"save".equals(action)) {
            response.sendRedirect(request.getContextPath() + "/exams");
            return;
        }

        int examId = parseId(request.getParameter("examId"));
        int passingMarks = parseId(request.getParameter("passingMarks"));

        if (examId <= 0) {
            response.sendRedirect(request.getContextPath() + "/exams");
            return;
        }

        try {
            // Read parallel arrays: candidateId[] and marks[]
            String[] candidateIds = request.getParameterValues("candidateId");
            String[] marksArr     = request.getParameterValues("marks");
            String[] remarksArr   = request.getParameterValues("remarks");

            List<ExamResult> results = new ArrayList<>();
            if (candidateIds != null) {
                for (int i = 0; i < candidateIds.length; i++) {
                    ExamResult er = new ExamResult();
                    er.setCandidateId(parseId(candidateIds[i]));
                    er.setMarksObtained(parseId(marksArr != null && i < marksArr.length ? marksArr[i] : "0"));
                    er.setRemarks(remarksArr != null && i < remarksArr.length ? remarksArr[i] : "");
                    results.add(er);
                }
            }

            examResultDAO.saveResults(examId, results, passingMarks);

        } catch (SQLException e) {
            throw new ServletException("Database error saving exam results", e);
        }

        response.sendRedirect(request.getContextPath() + "/exam-results?examId=" + examId + "&saved=1");
    }

    private int parseId(String value) {
        try {
            return value != null ? Integer.parseInt(value.trim()) : 0;
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void forward(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher(view);
        dispatcher.forward(request, response);
    }
}
