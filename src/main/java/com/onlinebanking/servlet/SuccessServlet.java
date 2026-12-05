package com.onlinebanking.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Displays transaction confirmation receipts using the Post-Redirect-Get pattern.
 */
@WebServlet("/customer/success")
public class SuccessServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("receiptTx") == null) {
            res.sendRedirect(req.getContextPath() + "/customer/dashboard");
            return;
        }

        req.setAttribute("receiptTitle", session.getAttribute("receiptTitle"));
        req.setAttribute("receiptMessage", session.getAttribute("receiptMessage"));
        req.setAttribute("receiptTx", session.getAttribute("receiptTx"));
        req.setAttribute("receiptBackUrl", session.getAttribute("receiptBackUrl"));
        req.setAttribute("receiptBackLabel", session.getAttribute("receiptBackLabel"));
        req.setAttribute("activeNav", "dashboard");

        req.getRequestDispatcher("/WEB-INF/jsp/common/success.jsp").forward(req, res);
    }
}
