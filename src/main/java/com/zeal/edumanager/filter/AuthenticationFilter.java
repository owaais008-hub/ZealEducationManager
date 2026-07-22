package com.zeal.edumanager.filter;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * AuthenticationFilter
 * -----------------------------------------------------------------------
 * Intercepts every incoming request and blocks access to protected
 * resources unless a valid authenticated session exists.
 * <p>
 * Public (unauthenticated) resources are the login page itself and
 * static assets (CSS/JS). Every module built after Authentication
 * (Candidate, Faculty, Course, Batch, Exam, Enquiry, Reports) is
 * automatically protected by this filter with no additional wiring.
 * -----------------------------------------------------------------------
 */
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    /** URL prefixes that do not require an authenticated session. */
    private static final String[] PUBLIC_PATHS = {
        "/login",
        "/assets/"
    };

    /**
     * No initialization required for this filter.
     *
     * @param filterConfig the filter configuration
     * @throws ServletException never thrown here
     */
    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // No initialization required
    }

    /**
     * Allows the request through if it targets a public path or the
     * session contains an authenticated user; otherwise redirects to
     * the login page.
     *
     * @param request  the incoming servlet request
     * @param response the outgoing servlet response
     * @param chain    the filter chain to continue if access is allowed
     * @throws IOException      if the redirect fails
     * @throws ServletException if the downstream chain throws one
     */
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String path = httpRequest.getRequestURI().substring(httpRequest.getContextPath().length());

        if (isPublicPath(path) || isAuthenticated(httpRequest)) {
            chain.doFilter(request, response);
        } else {
            httpResponse.sendRedirect(httpRequest.getContextPath() + "/login");
        }
    }

    /**
     * No cleanup required for this filter.
     */
    @Override
    public void destroy() {
        // No cleanup required
    }

    /**
     * Checks whether the given request path is exempt from
     * authentication.
     *
     * @param path the request path relative to the context root
     * @return true if the path is public
     */
    private boolean isPublicPath(String path) {
        for (String publicPath : PUBLIC_PATHS) {
            if (path.startsWith(publicPath)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Checks whether the current request carries a session with an
     * authenticated user.
     *
     * @param request the HTTP request
     * @return true if the user is logged in
     */
    private boolean isAuthenticated(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session != null && session.getAttribute("loggedInUser") != null;
    }
}
