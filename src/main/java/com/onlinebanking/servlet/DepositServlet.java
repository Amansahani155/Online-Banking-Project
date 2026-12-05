package com.onlinebanking.servlet;

import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.Transaction;
import com.onlinebanking.service.BankingService;
import com.onlinebanking.util.ServletHelper;
import com.onlinebanking.util.ValidationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Handles customer deposit requests.
 */
@WebServlet("/customer/deposit")
public class DepositServlet extends HttpServlet {

    private final BankingService bankingService = new BankingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        long userId = ServletHelper.getSessionUserId(req);
        List<BankAccount> accounts = bankingService.getUserAccounts(userId);
        req.setAttribute("accounts", accounts);
        req.setAttribute("selectedAccountId", ValidationUtil.parsePositiveLong(req.getParameter("accountId")));
        req.setAttribute("activeNav", "deposit");
        req.getRequestDispatcher("/WEB-INF/jsp/customer/deposit.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        long userId = ServletHelper.getSessionUserId(req);
        Long accountId = ValidationUtil.parsePositiveLong(req.getParameter("accountId"));
        BigDecimal amount = ValidationUtil.parsePositiveAmount(req.getParameter("amount"));
        String description = ValidationUtil.trimToEmpty(req.getParameter("description"));

        if (accountId == null) {
            ServletHelper.setFlashError(req, "Please select a valid account.");
            res.sendRedirect(req.getContextPath() + "/customer/deposit");
            return;
        }
        if (amount == null) {
            ServletHelper.setFlashError(req, "Please enter a valid positive deposit amount (up to 2 decimal places).");
            res.sendRedirect(req.getContextPath() + "/customer/deposit?accountId=" + accountId);
            return;
        }

        ServiceResult<Transaction> result = bankingService.deposit(userId, accountId, amount, description);
        if (!result.isSuccess()) {
            ServletHelper.setFlashError(req, result.getMessage());
            res.sendRedirect(req.getContextPath() + "/customer/deposit?accountId=" + accountId);
            return;
        }

        HttpSession session = req.getSession(false);
        session.setAttribute("receiptTitle", "Deposit Completed");
        session.setAttribute("receiptMessage", result.getMessage());
        session.setAttribute("receiptTx", result.getData());
        session.setAttribute("receiptBackUrl", "/customer/deposit");
        session.setAttribute("receiptBackLabel", "Make Another Deposit");
        res.sendRedirect(req.getContextPath() + "/customer/success");
    }
}
