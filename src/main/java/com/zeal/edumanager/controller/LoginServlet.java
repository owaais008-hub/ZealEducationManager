package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

import com.zeal.edumanager.dao.UserDAO;
import com.zeal.edumanager.model.User;
import com.zeal.edumanager.util.ValidationUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * LoginServlet
 * -----------------------------------------------------------------------
 * URL: /login
 * <p>
 * Controller responsible for the authentication flow. Contains no
 * business logic of its own - input validation is delegated to
 * {@link ValidationUtil} and credential verification is delegated to
 * {@link UserDAO#authenticate(String, String)}.
 * <p>
 * GET -&gt; displays the login form.
 * POST -&gt; validates and authenticates the submitted credentials, then
 * either creates an authenticated session and redirects to the
 * dashboard, or redisplays the form with an error message.
 * -----------------------------------------------------------------------
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final String LOGIN_VIEW = "/WEB-INF/views/login/login.jsp";

    private final UserDAO userDAO = new UserDAO();

    /**
     * Displays the login page. If the user already has an authenticated
     * session, redirects straight to the dashboard instead.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("loggedInUser") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        forwardToLogin(request, response);
    }

    /**
     * Handles a login form submission: validates input, authenticates
     * the credentials, and either establishes a session or returns an
     * error message.
     *
     * @param request  the HTTP request containing "username" and "password"
     * @param response the HTTP response
     * @throws ServletException if forwarding to the view fails
     * @throws IOException      if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (!ValidationUtil.isRequired(username) || !ValidationUtil.isRequired(password)) {
            request.setAttribute("errorMessage", "Username and password are both required.");
            request.setAttribute("submittedUsername", username);
            forwardToLogin(request, response);
            return;
        }

        try {
            Optional<User> authenticatedUser = userDAO.authenticate(username.trim(), password);

            if (authenticatedUser.isPresent()) {
                establishAuthenticatedSession(request, authenticatedUser.get());
                response.sendRedirect(request.getContextPath() + "/dashboard");
                return;
            }

            request.setAttribute("errorMessage", "Invalid username or password, or the account is inactive.");
            request.setAttribute("submittedUsername", username);
            forwardToLogin(request, response);

        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "A system error occurred. Please try again later.");
            forwardToLogin(request, response);
        } catch (Exception | NoClassDefFoundError e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "System error: " + e.getClass().getName() + " - " + e.getMessage());
            forwardToLogin(request, response);
        }
    }

    /**
     * Establishes a new authenticated session for the given user,
     * invalidating any pre-existing session first to prevent session
     * fixation attacks.
     *
     * @param request the HTTP request
     * @param user    the successfully authenticated User
     */
    private void establishAuthenticatedSession(HttpServletRequest request, User user) {
        HttpSession existingSession = request.getSession(false);
        if (existingSession != null) {
            existingSession.invalidate();
        }

        HttpSession newSession = request.getSession(true);
        newSession.setAttribute("loggedInUser", user);
        newSession.setMaxInactiveInterval(30 * 60); // 30 minutes
    }

    /**
     * Forwards the request to the login JSP view.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @throws ServletException if the forward fails
     * @throws IOException      if an I/O error occurs
     */
    private void forwardToLogin(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher(LOGIN_VIEW);
        dispatcher.forward(request, response);
    }
}
