package com.onlinebanking.servlet;

import com.onlinebanking.model.DashboardStats;
import com.onlinebanking.model.Transaction;
import com.onlinebanking.service.AdminService;
import com.onlinebanking.util.ServletHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

/**
 * Serves the Admin Dashboard and Operational Reports pages.
 */
@WebServlet(urlPatterns = {"/admin/dashboard", "/admin/reports"})
public class AdminServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        DashboardStats stats = adminService.getDashboardStats();
        List<Transaction> recentTransactions = adminService.searchTransactions(
                null, null, null, null, null, null, null, null);

        req.setAttribute("stats", stats);
        req.setAttribute("recentTransactions",
                recentTransactions.size() > 10 ? recentTransactions.subList(0, 10) : recentTransactions);

        String path = req.getServletPath();
        if ("/admin/reports".equals(path)) {
            req.setAttribute("allTransactionsCount", recentTransactions.size());
            req.setAttribute("activeNav", "reports");
            req.getRequestDispatcher("/WEB-INF/jsp/admin/reports.jsp").forward(req, res);
        } else {
            req.setAttribute("activeNav", "admin-dashboard");
            req.getRequestDispatcher("/WEB-INF/jsp/admin/admin-dashboard.jsp").forward(req, res);
        }
    }
}
