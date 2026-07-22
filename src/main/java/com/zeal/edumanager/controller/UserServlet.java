package com.zeal.edumanager.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.zeal.edumanager.dao.UserDAO;
import com.zeal.edumanager.model.User;
import com.zeal.edumanager.util.PasswordUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * UserServlet
 * -----------------------------------------------------------------------
 * URL: /users
 * <p>
 * CRUD controller for the User Management module. Only accessible to
 * users with ADMIN role (enforced by AuthenticationFilter + check here).
 * <ul>
 *   <li>GET  action=list (default) - list all users</li>
 *   <li>GET  action=new           - blank create form</li>
 *   <li>GET  action=edit&id=N     - pre-populated edit form</li>
 *   <li>POST action=create        - validate and insert new user</li>
 *   <li>POST action=update        - validate and update user</li>
 *   <li>POST action=delete&id=N   - delete user</li>
 * </ul>
 * -----------------------------------------------------------------------
 */
@WebServlet("/users")
public class UserServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String LIST_VIEW = "/WEB-INF/views/users/user-list.jsp";
    private static final String FORM_VIEW = "/WEB-INF/views/users/user-form.jsp";

    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) action = "list";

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
            throw new ServletException("Database error in UserServlet", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (!isAdmin(request)) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }

        String action = request.getParameter("action");
        if (action == null) action = "";

        try {
            switch (action) {
                case "create":
                    saveUser(request, response, false);
                    break;
                case "update":
                    saveUser(request, response, true);
                    break;
                case "delete":
                    int delId = parseId(request.getParameter("id"));
                    // Prevent admin from deleting own account
                    User loggedIn = (User) request.getSession().getAttribute("loggedInUser");
                    if (loggedIn != null && loggedIn.getUserId() == delId) {
                        response.sendRedirect(request.getContextPath() + "/users?error=selfdelete");
                        return;
                    }
                    userDAO.delete(delId);
                    response.sendRedirect(request.getContextPath() + "/users");
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/users");
            }
        } catch (SQLException e) {
            throw new ServletException("Database error in UserServlet", e);
        }
    }

    private void showList(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException, SQLException {
        request.setAttribute("users", userDAO.findAll());
        request.setAttribute("pageTitle", "User Management");
        request.setAttribute("activePage", "users");
        forward(request, response, LIST_VIEW);
    }

    private void showForm(HttpServletRequest request, HttpServletResponse response, Integer userId)
            throws ServletException, IOException, SQLException {
        User user;
        if (userId != null && userId > 0) {
            Optional<User> existing = userDAO.findById(userId);
            if (existing.isEmpty()) {
                response.sendRedirect(request.getContextPath() + "/users");
                return;
            }
            user = existing.get();
            request.setAttribute("pageTitle", "Edit User");
        } else {
            user = new User();
            user.setStatus("ACTIVE");
            user.setRole("STAFF");
            request.setAttribute("pageTitle", "Add User");
        }
        request.setAttribute("user", user);
        request.setAttribute("activePage", "users");
        forward(request, response, FORM_VIEW);
    }

    private void saveUser(HttpServletRequest request, HttpServletResponse response, boolean isUpdate)
            throws ServletException, IOException, SQLException {

        User user = new User();
        if (isUpdate) {
            user.setUserId(parseId(request.getParameter("userId")));
        }
        user.setUsername(trim(request.getParameter("username")));
        user.setFullName(trim(request.getParameter("fullName")));
        user.setEmail(trim(request.getParameter("email")));
        user.setRole(request.getParameter("role") != null ? request.getParameter("role") : "STAFF");
        user.setStatus(request.getParameter("status") != null ? request.getParameter("status") : "ACTIVE");
        String password = request.getParameter("password");

        List<String> errors = validate(user, password, isUpdate);
        if (!errors.isEmpty()) {
            request.setAttribute("errors", errors);
            request.setAttribute("user", user);
            request.setAttribute("pageTitle", isUpdate ? "Edit User" : "Add User");
            request.setAttribute("activePage", "users");
            forward(request, response, FORM_VIEW);
            return;
        }

        if (isUpdate) {
            userDAO.update(user, password);
        } else {
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            userDAO.createUser(user);
        }
        response.sendRedirect(request.getContextPath() + "/users");
    }

    private List<String> validate(User user, String password, boolean isUpdate) {
        List<String> errors = new ArrayList<>();
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            errors.add("Username is required.");
        }
        if (user.getFullName() == null || user.getFullName().isEmpty()) {
            errors.add("Full name is required.");
        }
        if (user.getEmail() == null || user.getEmail().isEmpty() || !user.getEmail().contains("@")) {
            errors.add("A valid email address is required.");
        }
        if (!isUpdate && (password == null || password.trim().length() < 6)) {
            errors.add("Password must be at least 6 characters.");
        }
        if (isUpdate && password != null && !password.trim().isEmpty() && password.trim().length() < 6) {
            errors.add("New password must be at least 6 characters (leave blank to keep current).");
        }
        if (!List.of("ADMIN", "STAFF").contains(user.getRole())) {
            errors.add("Please select a valid role.");
        }
        if (!List.of("ACTIVE", "INACTIVE").contains(user.getStatus())) {
            errors.add("Please select a valid status.");
        }
        return errors;
    }

    private boolean isAdmin(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return false;
        User u = (User) session.getAttribute("loggedInUser");
        return u != null && "ADMIN".equals(u.getRole());
    }

    private int parseId(String value) {
        try { return value != null ? Integer.parseInt(value.trim()) : 0; }
        catch (NumberFormatException e) { return 0; }
    }

    private String trim(String value) {
        return (value != null && !value.trim().isEmpty()) ? value.trim() : null;
    }

    private void forward(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        RequestDispatcher dispatcher = request.getRequestDispatcher(view);
        dispatcher.forward(request, response);
    }
}
