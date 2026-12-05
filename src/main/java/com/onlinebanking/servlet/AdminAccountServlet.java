package com.onlinebanking.servlet;

import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.User;
import com.onlinebanking.service.AdminService;
import com.onlinebanking.service.BankingService;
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
 * Allows administrators to view all bank accounts, open accounts for customers,
 * and update account status or interest rates.
 */
@WebServlet("/admin/accounts")
public class AdminAccountServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();
    private final BankingService bankingService = new BankingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        String typeFilter = ValidationUtil.trimToEmpty(req.getParameter("type"));
        String statusFilter = ValidationUtil.trimToEmpty(req.getParameter("status"));
        String search = ValidationUtil.trimToEmpty(req.getParameter("search"));

        List<BankAccount> accounts = adminService.listAccounts(typeFilter, statusFilter, search);
        List<User> customers = adminService.listUsers("CUSTOMER", null);

        req.setAttribute("accounts", accounts);
        req.setAttribute("customers", customers);
        req.setAttribute("typeFilter", typeFilter);
        req.setAttribute("statusFilter", statusFilter);
        req.setAttribute("searchValue", search);
        req.setAttribute("activeNav", "admin-accounts");

        req.getRequestDispatcher("/WEB-INF/jsp/admin/manage-accounts.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String action = ValidationUtil.trimToEmpty(req.getParameter("action"));

        if ("create".equalsIgnoreCase(action)) {
            Long customerId = ValidationUtil.parsePositiveLong(req.getParameter("customerId"));
            String accountType = req.getParameter("accountType");
            BigDecimal initialDeposit = ValidationUtil.isBlank(req.getParameter("initialDeposit"))
                    ? BigDecimal.ZERO
                    : ValidationUtil.parseNonNegativeAmount(req.getParameter("initialDeposit"));

            if (customerId == null || initialDeposit == null) {
                ServletHelper.setFlashError(req, "Please select a valid customer and non-negative opening deposit.");
            } else {
                ServiceResult<BankAccount> result = bankingService.openAccount(customerId, accountType, initialDeposit);
                if (result.isSuccess()) {
                    ServletHelper.setFlashSuccess(req, result.getMessage());
                } else {
                    ServletHelper.setFlashError(req, result.getMessage());
                }
            }
        } else if ("update".equalsIgnoreCase(action)) {
            Long accountId = ValidationUtil.parsePositiveLong(req.getParameter("accountId"));
            String status = req.getParameter("status");
            BigDecimal interestRate = ValidationUtil.parseNonNegativeAmount(req.getParameter("interestRate"));

            if (accountId == null || interestRate == null) {
                ServletHelper.setFlashError(req, "Invalid account ID or interest rate.");
            } else {
                ServiceResult<Void> result = adminService.updateAccount(accountId, status, interestRate);
                if (result.isSuccess()) {
                    ServletHelper.setFlashSuccess(req, result.getMessage());
                } else {
                    ServletHelper.setFlashError(req, result.getMessage());
                }
            }
        } else {
            ServletHelper.setFlashError(req, "Unsupported action.");
        }

        res.sendRedirect(req.getContextPath() + "/admin/accounts");
    }
}
