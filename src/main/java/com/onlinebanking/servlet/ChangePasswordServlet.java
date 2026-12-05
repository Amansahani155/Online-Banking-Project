package com.onlinebanking.servlet;

import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.service.AuthService;
import com.onlinebanking.util.CsrfUtil;
import com.onlinebanking.util.ServletHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Handles password changes for authenticated customers.
 */
@WebServlet("/customer/change-password")
public class ChangePasswordServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        req.setAttribute("activeNav", "password");
        req.getRequestDispatcher("/WEB-INF/jsp/customer/change-password.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        long userId = ServletHelper.getSessionUserId(req);
        String currentPassword = req.getParameter("currentPassword");
        String newPassword = req.getParameter("newPassword");
        String confirmPassword = req.getParameter("confirmPassword");

        ServiceResult<Void> result = authService.changePassword(userId, currentPassword, newPassword, confirmPassword);
        if (result.isSuccess()) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                req.changeSessionId();
                CsrfUtil.rotateToken(session);
            }
            ServletHelper.setFlashSuccess(req, result.getMessage());
        } else {
            ServletHelper.setFlashError(req, result.getMessage());
        }
        res.sendRedirect(req.getContextPath() + "/customer/change-password");
    }
}
