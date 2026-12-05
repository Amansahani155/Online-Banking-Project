package com.onlinebanking.filter;

import com.onlinebanking.util.CsrfUtil;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

/**
 * Enforces synchronizer-token CSRF protection on all state-changing HTTP requests.
 */
public class CsrfFilter implements Filter {

    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (!(request instanceof HttpServletRequest req) || !(response instanceof HttpServletResponse res)) {
            chain.doFilter(request, response);
            return;
        }

        String uri = req.getRequestURI();
        String ctx = req.getContextPath();
        if (uri.startsWith(ctx + "/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        String method = req.getMethod();
        if (SAFE_METHODS.contains(method)) {
            HttpSession session = req.getSession(true);
            String token = CsrfUtil.getOrCreateToken(session);
            req.setAttribute(CsrfUtil.CSRF_SESSION_ATTR, token);
            chain.doFilter(request, response);
            return;
        }

        if (!CsrfUtil.isValidToken(req)) {
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.setAttribute("errorTitle", "Security Validation Failed (403)");
            req.setAttribute("errorMessage",
                    "Your security token was missing or expired. Please go back, refresh the form, and try again.");
            req.getRequestDispatcher("/WEB-INF/jsp/common/access-denied.jsp").forward(req, res);
            return;
        }

        HttpSession session = req.getSession(false);
        if (session != null) {
            req.setAttribute(CsrfUtil.CSRF_SESSION_ATTR, CsrfUtil.getOrCreateToken(session));
        }
        chain.doFilter(request, response);
    }
}
