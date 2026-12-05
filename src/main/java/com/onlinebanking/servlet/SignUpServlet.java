package com.onlinebanking.servlet;

import com.onlinebanking.dao.SystemSettingDAO;
import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.User;
import com.onlinebanking.service.AuthService;
import com.onlinebanking.util.ServletHelper;
import com.onlinebanking.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Handles new customer registration.
 */
@WebServlet("/signup")
public class SignUpServlet extends HttpServlet {

    private final AuthService authService = new AuthService();
    private final SystemSettingDAO settingDAO = new SystemSettingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        try {
            req.setAttribute("registrationOpen", settingDAO.getBooleanValue("allow_customer_registration", true));
        } catch (SQLException ex) {
            req.setAttribute("registrationOpen", true);
        }
        req.getRequestDispatcher("/WEB-INF/jsp/auth/signup.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String username = ValidationUtil.trimToEmpty(req.getParameter("username"));
        String password = req.getParameter("password");
        String confirmPassword = req.getParameter("confirmPassword");
        String fullName = ValidationUtil.trimToEmpty(req.getParameter("fullName"));
        String email = ValidationUtil.trimToEmpty(req.getParameter("email"));
        String phone = ValidationUtil.trimToEmpty(req.getParameter("phone"));
        String address = ValidationUtil.trimToEmpty(req.getParameter("address"));

        ServiceResult<User> result = authService.registerCustomer(
                username, password, confirmPassword, fullName, email, phone, address);

        if (!result.isSuccess()) {
            req.setAttribute("errorMessage", result.getMessage());
            req.setAttribute("usernameValue", username);
            req.setAttribute("fullNameValue", fullName);
            req.setAttribute("emailValue", email);
            req.setAttribute("phoneValue", phone);
            req.setAttribute("addressValue", address);
            req.setAttribute("registrationOpen", true);
            req.getRequestDispatcher("/WEB-INF/jsp/auth/signup.jsp").forward(req, res);
            return;
        }

        ServletHelper.setFlashSuccess(req, result.getMessage());
        res.sendRedirect(req.getContextPath() + "/login");
    }
}
