package com.onlinebanking.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Restricts /customer/* routes to users with the CUSTOMER role.
 */
public class CustomerFilter implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        HttpSession session = req.getSession(false);
        Object role = session != null ? session.getAttribute("role") : null;
        if (!"CUSTOMER".equals(role)) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorTitle", "Customer Portal Access Required (403)");
            req.setAttribute("errorMessage", "This portal is reserved for customer accounts.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/access-denied.jsp").forward(req, res);
            return;
        }

        chain.doFilter(request, response);
    }
}
