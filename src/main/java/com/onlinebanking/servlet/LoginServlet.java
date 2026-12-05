package com.onlinebanking.servlet;

import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.User;
import com.onlinebanking.service.AuthService;
import com.onlinebanking.util.CsrfUtil;
import com.onlinebanking.util.ServletHelper;
import com.onlinebanking.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Handles user login with BCrypt verification and session fixation protection.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession existing = req.getSession(false);
        if (existing != null && existing.getAttribute("userId") instanceof Long) {
            Object role = existing.getAttribute("role");
            String target = "ADMIN".equals(role) ? "/admin/dashboard" : "/customer/dashboard";
            res.sendRedirect(req.getContextPath() + target);
            return;
        }

        ServletHelper.consumeFlashMessages(req);
        if ("required".equals(req.getParameter("auth"))) {
            req.setAttribute("errorMessage", "Please sign in to access your banking portal.");
        } else if ("inactive".equals(req.getParameter("auth"))) {
            req.setAttribute("errorMessage", "Your session ended because your account is inactive or locked.");
        } else if ("true".equals(req.getParameter("loggedOut"))) {
            req.setAttribute("successMessage", "You have been securely logged out.");
        }

        req.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String username = ValidationUtil.trimToEmpty(req.getParameter("username"));
        String password = req.getParameter("password");

        ServiceResult<User> result = authService.authenticate(username, password);
        if (!result.isSuccess()) {
            req.setAttribute("errorMessage", result.getMessage());
            req.setAttribute("usernameValue", username);
            req.getRequestDispatcher("/WEB-INF/jsp/auth/login.jsp").forward(req, res);
            return;
        }

        User user = result.getData();

        // Prevent session fixation: invalidate previous session and issue a fresh one
        HttpSession oldSession = req.getSession(false);
        if (oldSession != null) {
            oldSession.invalidate();
        }
        HttpSession newSession = req.getSession(true);
        newSession.setAttribute("userId", user.getUserId());
        newSession.setAttribute("username", user.getUsername());
        newSession.setAttribute("fullName", user.getFullName());
        newSession.setAttribute("role", user.getRole());
        CsrfUtil.rotateToken(newSession);

        String target = user.isAdmin() ? "/admin/dashboard" : "/customer/dashboard";
        res.sendRedirect(req.getContextPath() + target);
    }
}
