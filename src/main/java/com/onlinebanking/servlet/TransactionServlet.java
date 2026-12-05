package com.onlinebanking.servlet;

import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.Transaction;
import com.onlinebanking.service.BankingService;
import com.onlinebanking.util.ServletHelper;
import com.onlinebanking.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/**
 * Displays and filters the authenticated customer's transaction history.
 */
@WebServlet("/customer/transactions")
public class TransactionServlet extends HttpServlet {

    private final BankingService bankingService = new BankingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        long userId = ServletHelper.getSessionUserId(req);

        Long accountId = ValidationUtil.parsePositiveLong(req.getParameter("accountId"));
        String type = ValidationUtil.trimToEmpty(req.getParameter("type"));
        LocalDate startDate = ValidationUtil.parseDate(req.getParameter("startDate"));
        LocalDate endDate = ValidationUtil.parseDate(req.getParameter("endDate"));
        String search = ValidationUtil.trimToEmpty(req.getParameter("search"));

        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            req.setAttribute("errorMessage", "Start date cannot be after end date.");
            startDate = null;
            endDate = null;
        }

        List<BankAccount> accounts = bankingService.getUserAccounts(userId);
        List<Transaction> transactions = bankingService.getCustomerTransactions(
                userId, accountId, type, startDate, endDate, search, 200);

        req.setAttribute("accounts", accounts);
        req.setAttribute("transactions", transactions);
        req.setAttribute("selectedAccountId", accountId);
        req.setAttribute("selectedType", type);
        req.setAttribute("startDate", req.getParameter("startDate"));
        req.setAttribute("endDate", req.getParameter("endDate"));
        req.setAttribute("searchValue", search);
        req.setAttribute("activeNav", "transactions");

        req.getRequestDispatcher("/WEB-INF/jsp/customer/transaction-history.jsp").forward(req, res);
    }
}
