package com.onlinebanking.servlet;

import com.onlinebanking.model.Transaction;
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
import java.time.LocalDate;
import java.util.List;

/**
 * Allows administrators to monitor, search, and filter all system transactions.
 */
@WebServlet("/admin/transactions")
public class AdminTransactionServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);

        String type = ValidationUtil.trimToEmpty(req.getParameter("type"));
        String username = ValidationUtil.trimToEmpty(req.getParameter("username"));
        String accountNumber = ValidationUtil.trimToEmpty(req.getParameter("accountNumber"));
        LocalDate startDate = ValidationUtil.parseDate(req.getParameter("startDate"));
        LocalDate endDate = ValidationUtil.parseDate(req.getParameter("endDate"));
        BigDecimal minAmount = ValidationUtil.parseNonNegativeAmount(req.getParameter("minAmount"));
        BigDecimal maxAmount = ValidationUtil.parseNonNegativeAmount(req.getParameter("maxAmount"));
        String search = ValidationUtil.trimToEmpty(req.getParameter("search"));

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            req.setAttribute("errorMessage", "Start date cannot be after end date.");
            startDate = null;
            endDate = null;
        }

        List<Transaction> transactions = adminService.searchTransactions(
                type, username, accountNumber, startDate, endDate, minAmount, maxAmount, search);

        req.setAttribute("transactions", transactions);
        req.setAttribute("selectedType", type);
        req.setAttribute("usernameFilter", username);
        req.setAttribute("accountNumberFilter", accountNumber);
        req.setAttribute("startDate", req.getParameter("startDate"));
        req.setAttribute("endDate", req.getParameter("endDate"));
        req.setAttribute("minAmount", req.getParameter("minAmount"));
        req.setAttribute("maxAmount", req.getParameter("maxAmount"));
        req.setAttribute("searchValue", search);
        req.setAttribute("activeNav", "admin-transactions");

        req.getRequestDispatcher("/WEB-INF/jsp/admin/monitor-transactions.jsp").forward(req, res);
    }
}
