package com.onlinebanking.servlet;

import com.onlinebanking.dao.SystemSettingDAO;
import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.ServiceResult;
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
import java.sql.SQLException;
import java.util.List;

/**
 * Displays customer checking and savings accounts and handles opening new accounts.
 */
@WebServlet("/customer/accounts")
public class AccountServlet extends HttpServlet {

    private final BankingService bankingService = new BankingService();
    private final SystemSettingDAO settingDAO = new SystemSettingDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        long userId = ServletHelper.getSessionUserId(req);

        List<BankAccount> accounts = bankingService.getUserAccounts(userId);
        req.setAttribute("accounts", accounts);
        req.setAttribute("totalBalance", bankingService.getTotalBalance(userId));
        try {
            req.setAttribute("defaultInterestRate",
                    settingDAO.getDecimalValue("default_savings_interest_rate", new BigDecimal("3.50")));
            req.setAttribute("maxDepositLimit",
                    settingDAO.getDecimalValue("max_deposit_limit", new BigDecimal("50000.00")));
        } catch (SQLException ex) {
            req.setAttribute("defaultInterestRate", new BigDecimal("3.50"));
            req.setAttribute("maxDepositLimit", new BigDecimal("50000.00"));
        }
        req.setAttribute("activeNav", "accounts");

        req.getRequestDispatcher("/WEB-INF/jsp/customer/account-overview.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        long userId = ServletHelper.getSessionUserId(req);
        String accountType = req.getParameter("accountType");
        String rawDeposit = req.getParameter("initialDeposit");

        BigDecimal initialDeposit = ValidationUtil.isBlank(rawDeposit)
                ? BigDecimal.ZERO
                : ValidationUtil.parseNonNegativeAmount(rawDeposit);
        if (initialDeposit == null) {
            ServletHelper.setFlashError(req, "Opening deposit must be a valid non-negative amount (up to 2 decimals).");
            res.sendRedirect(req.getContextPath() + "/customer/accounts");
            return;
        }

        ServiceResult<BankAccount> result = bankingService.openAccount(userId, accountType, initialDeposit);
        if (result.isSuccess()) {
            ServletHelper.setFlashSuccess(req, result.getMessage());
        } else {
            ServletHelper.setFlashError(req, result.getMessage());
        }
        res.sendRedirect(req.getContextPath() + "/customer/accounts");
    }
}
