package com.onlinebanking.servlet;

import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.User;
import com.onlinebanking.service.AuthService;
import com.onlinebanking.util.ServletHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Displays and updates the authenticated customer's profile information.
 */
@WebServlet("/customer/profile")
public class ProfileServlet extends HttpServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        long userId = ServletHelper.getSessionUserId(req);
        User user = authService.getUserById(userId).orElse(null);
        req.setAttribute("profileUser", user);
        req.setAttribute("activeNav", "profile");
        req.getRequestDispatcher("/WEB-INF/jsp/customer/profile.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        long userId = ServletHelper.getSessionUserId(req);
        String fullName = req.getParameter("fullName");
        String email = req.getParameter("email");
        String phone = req.getParameter("phone");
        String address = req.getParameter("address");

        ServiceResult<User> result = authService.updateProfile(userId, fullName, email, phone, address);
        if (result.isSuccess()) {
            HttpSession session = req.getSession(false);
            if (session != null && result.getData() != null) {
                session.setAttribute("fullName", result.getData().getFullName());
            }
            ServletHelper.setFlashSuccess(req, result.getMessage());
        } else {
            ServletHelper.setFlashError(req, result.getMessage());
        }
        res.sendRedirect(req.getContextPath() + "/customer/profile");
    }
}
