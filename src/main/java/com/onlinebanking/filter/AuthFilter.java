package com.onlinebanking.filter;

import com.onlinebanking.dao.UserDAO;
import com.onlinebanking.model.User;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Ensures the request has a valid authenticated user session and that the user remains ACTIVE.
 */
public class AuthFilter implements Filter {

    private final UserDAO userDAO = new UserDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        if (session == null || !(session.getAttribute("userId") instanceof Long userId)) {
            res.sendRedirect(req.getContextPath() + "/login?auth=required");
            return;
        }

        try {
            Optional<User> optUser = userDAO.findById(userId);
            if (optUser.isEmpty() || !optUser.get().isActive()) {
                session.invalidate();
                res.sendRedirect(req.getContextPath() + "/login?auth=inactive");
                return;
            }
            User currentUser = optUser.get();
            session.setAttribute("role", currentUser.getRole());
            session.setAttribute("fullName", currentUser.getFullName());
            session.setAttribute("username", currentUser.getUsername());
            req.setAttribute("currentUser", currentUser);
        } catch (SQLException ex) {
            res.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Unable to verify session user.");
            return;
        }

        chain.doFilter(request, response);
    }
}
