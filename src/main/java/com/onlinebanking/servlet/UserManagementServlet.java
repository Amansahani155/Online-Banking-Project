package com.onlinebanking.servlet;

import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.User;
import com.onlinebanking.service.AdminService;
import com.onlinebanking.util.ServletHelper;
import com.onlinebanking.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Handles creating, viewing, updating, and deleting customer and admin users.
 */
@WebServlet("/admin/users")
public class UserManagementServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        String roleFilter = ValidationUtil.trimToEmpty(req.getParameter("role"));
        String search = ValidationUtil.trimToEmpty(req.getParameter("search"));
        Long editId = ValidationUtil.parsePositiveLong(req.getParameter("editId"));

        List<User> users = adminService.listUsers(roleFilter, search);
        req.setAttribute("users", users);
        req.setAttribute("roleFilter", roleFilter);
        req.setAttribute("searchValue", search);

        if (editId != null) {
            adminService.getUserById(editId).ifPresent(u -> req.setAttribute("editUser", u));
        }

        req.setAttribute("activeNav", "admin-users");
        req.getRequestDispatcher("/WEB-INF/jsp/admin/manage-users.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        long actingAdminId = ServletHelper.getSessionUserId(req);
        String action = ValidationUtil.trimToEmpty(req.getParameter("action"));

        if ("create".equalsIgnoreCase(action)) {
            BigDecimal initialDeposit = ValidationUtil.isBlank(req.getParameter("initialDeposit"))
                    ? BigDecimal.ZERO
                    : ValidationUtil.parseNonNegativeAmount(req.getParameter("initialDeposit"));
            if (initialDeposit == null) {
                ServletHelper.setFlashError(req, "Initial deposit must be a valid non-negative amount.");
                res.sendRedirect(req.getContextPath() + "/admin/users");
                return;
            }
            ServiceResult<User> result = adminService.createUser(
                    req.getParameter("username"),
                    req.getParameter("password"),
                    req.getParameter("fullName"),
                    req.getParameter("email"),
                    req.getParameter("phone"),
                    req.getParameter("address"),
                    req.getParameter("role"),
                    req.getParameter("initialAccountType"),
                    initialDeposit
            );
            setFlash(req, result);
        } else if ("update".equalsIgnoreCase(action)) {
            Long targetId = ValidationUtil.parsePositiveLong(req.getParameter("userId"));
            if (targetId == null) {
                ServletHelper.setFlashError(req, "Invalid user ID.");
            } else {
                ServiceResult<Void> result = adminService.updateUser(
                        actingAdminId,
                        targetId,
                        req.getParameter("fullName"),
                        req.getParameter("email"),
                        req.getParameter("phone"),
                        req.getParameter("address"),
                        req.getParameter("role"),
                        req.getParameter("status")
                );
                setFlash(req, result);
            }
        } else if ("delete".equalsIgnoreCase(action)) {
            Long targetId = ValidationUtil.parsePositiveLong(req.getParameter("userId"));
            if (targetId == null) {
                ServletHelper.setFlashError(req, "Invalid user ID.");
            } else {
                ServiceResult<Void> result = adminService.deleteUser(actingAdminId, targetId);
                setFlash(req, result);
            }
        } else {
            ServletHelper.setFlashError(req, "Unsupported action.");
        }

        res.sendRedirect(req.getContextPath() + "/admin/users");
    }

    private void setFlash(HttpServletRequest req, ServiceResult<?> result) {
        if (result.isSuccess()) {
            ServletHelper.setFlashSuccess(req, result.getMessage());
        } else {
            ServletHelper.setFlashError(req, result.getMessage());
        }
    }
}
