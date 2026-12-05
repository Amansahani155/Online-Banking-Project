package com.onlinebanking.servlet;

import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.Transaction;
import com.onlinebanking.service.BankingService;
import com.onlinebanking.util.ServletHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

/**
 * Customer dashboard overview showing balances, accounts, and recent transactions.
 */
@WebServlet("/customer/dashboard")
public class DashboardServlet extends HttpServlet {

    private final BankingService bankingService = new BankingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        long userId = ServletHelper.getSessionUserId(req);

        List<BankAccount> accounts = bankingService.getUserAccounts(userId);
        BigDecimal totalBalance = bankingService.getTotalBalance(userId);
        List<Transaction> recentTransactions = bankingService.getCustomerTransactions(
                userId, null, null, null, null, null, 8);

        BigDecimal checkingTotal = BigDecimal.ZERO;
        BigDecimal savingsTotal = BigDecimal.ZERO;
        for (BankAccount acc : accounts) {
            if (!"CLOSED".equalsIgnoreCase(acc.getStatus())) {
                if ("CHECKING".equalsIgnoreCase(acc.getAccountType())) {
                    checkingTotal = checkingTotal.add(acc.getBalance());
                } else if ("SAVINGS".equalsIgnoreCase(acc.getAccountType())) {
                    savingsTotal = savingsTotal.add(acc.getBalance());
                }
            }
        }

        req.setAttribute("accounts", accounts);
        req.setAttribute("totalBalance", totalBalance);
        req.setAttribute("checkingTotal", checkingTotal);
        req.setAttribute("savingsTotal", savingsTotal);
        req.setAttribute("recentTransactions", recentTransactions);
        req.setAttribute("activeNav", "dashboard");

        req.getRequestDispatcher("/WEB-INF/jsp/customer/dashboard.jsp").forward(req, res);
    }
}
