package com.zeal.edumanager.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * LogoutServlet
 * -----------------------------------------------------------------------
 * URL: /logout
 * <p>
 * Invalidates the current session, if one exists, and redirects the
 * user back to the login page. Accepts both GET (a plain link/button)
 * and POST for flexibility.
 * -----------------------------------------------------------------------
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Handles GET requests to /logout (e.g. a navbar "Logout" link).
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException never thrown here, declared for override compatibility
     * @throws IOException      if the redirect fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        invalidateSessionAndRedirect(request, response);
    }

    /**
     * Handles POST requests to /logout (e.g. a logout form submission).
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException never thrown here, declared for override compatibility
     * @throws IOException      if the redirect fails
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        invalidateSessionAndRedirect(request, response);
    }

    /**
     * Invalidates the current session (if present) and redirects to the
     * login page.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws IOException if the redirect fails
     */
    private void invalidateSessionAndRedirect(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        response.sendRedirect(request.getContextPath() + "/login");
    }
}
