package com.zeal.edumanager.controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * RootRedirectServlet
 * -----------------------------------------------------------------------
 * URL: "" (the context root, e.g. http://localhost:8080/ZealEducationManager/)
 * <p>
 * The Jakarta Servlet specification treats the empty-string URL pattern
 * as matching the context root exactly - it does not intercept any
 * other request, so it cannot interfere with {@code AuthenticationFilter}
 * or any other servlet mapping.
 * <p>
 * This servlet exists purely so that visiting the application's base
 * URL does not 404. It sends an already-authenticated user straight to
 * {@code /dashboard}, and everyone else to {@code /login}.
 * -----------------------------------------------------------------------
 */
@WebServlet("")
public class RootRedirectServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /**
     * Redirects a request to the context root to {@code /dashboard} if
     * an authenticated session exists, otherwise to {@code /login}.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException never thrown here, declared for override compatibility
     * @throws IOException      if the redirect fails
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        boolean loggedIn = (session != null && session.getAttribute("loggedInUser") != null);

        if (loggedIn) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } else {
            response.sendRedirect(request.getContextPath() + "/login");
        }
    }
}
