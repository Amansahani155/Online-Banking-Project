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
 * Handles atomic transfers between own accounts or to another customer's account number.
 */
@WebServlet("/customer/transfer")
public class TransferServlet extends HttpServlet {

    private final BankingService bankingService = new BankingService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        long userId = ServletHelper.getSessionUserId(req);
        List<BankAccount> accounts = bankingService.getUserAccounts(userId);
        req.setAttribute("accounts", accounts);
        req.setAttribute("activeNav", "transfer");
        req.getRequestDispatcher("/WEB-INF/jsp/customer/transfer.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        long userId = ServletHelper.getSessionUserId(req);
        Long sourceAccountId = ValidationUtil.parsePositiveLong(req.getParameter("sourceAccountId"));
        String transferMode = ValidationUtil.trimToEmpty(req.getParameter("transferMode"));
        Long destinationAccountId = ValidationUtil.parsePositiveLong(req.getParameter("destinationAccountId"));
        String destinationAccountNumber = ValidationUtil.trimToEmpty(req.getParameter("destinationAccountNumber"));
        BigDecimal amount = ValidationUtil.parsePositiveAmount(req.getParameter("amount"));
        String description = ValidationUtil.trimToEmpty(req.getParameter("description"));

        if (sourceAccountId == null) {
            ServletHelper.setFlashError(req, "Please select a source account.");
            res.sendRedirect(req.getContextPath() + "/customer/transfer");
            return;
        }
        if (amount == null) {
            ServletHelper.setFlashError(req, "Please enter a valid positive transfer amount (up to 2 decimal places).");
            res.sendRedirect(req.getContextPath() + "/customer/transfer");
            return;
        }

        ServiceResult<Transaction> result;
        if ("external".equalsIgnoreCase(transferMode) || (destinationAccountId == null && !destinationAccountNumber.isEmpty())) {
            result = bankingService.transferByAccountNumber(
                    userId, sourceAccountId, destinationAccountNumber, amount, description);
        } else if (destinationAccountId != null) {
            result = bankingService.transfer(
                    userId, sourceAccountId, destinationAccountId, amount, description);
        } else {
            ServletHelper.setFlashError(req, "Please select a destination account or enter a destination account number.");
            res.sendRedirect(req.getContextPath() + "/customer/transfer");
            return;
        }

        if (!result.isSuccess()) {
            ServletHelper.setFlashError(req, result.getMessage());
            res.sendRedirect(req.getContextPath() + "/customer/transfer");
            return;
        }

        HttpSession session = req.getSession(false);
        session.setAttribute("receiptTitle", "Transfer Completed");
        session.setAttribute("receiptMessage", result.getMessage());
        session.setAttribute("receiptTx", result.getData());
        session.setAttribute("receiptBackUrl", "/customer/transfer");
        session.setAttribute("receiptBackLabel", "Make Another Transfer");
        res.sendRedirect(req.getContextPath() + "/customer/success");
    }
}
