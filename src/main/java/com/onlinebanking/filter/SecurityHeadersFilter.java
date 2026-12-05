package com.onlinebanking.filter;

import com.onlinebanking.dao.SystemSettingDAO;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Applies UTF-8 encoding, HTTP security headers, and common UI attributes.
 */
public class SecurityHeadersFilter implements Filter {

    private final SystemSettingDAO settingDAO = new SystemSettingDAO();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");

        if (request instanceof HttpServletRequest req && response instanceof HttpServletResponse res) {
            res.setHeader("X-Content-Type-Options", "nosniff");
            res.setHeader("X-Frame-Options", "DENY");
            res.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
            res.setHeader("Content-Security-Policy",
                    "default-src 'self'; style-src 'self'; script-src 'self'; img-src 'self' data:; form-action 'self'; frame-ancestors 'none'");

            String uri = req.getRequestURI();
            String ctx = req.getContextPath();
            boolean isStaticAsset = uri.startsWith(ctx + "/assets/");
            if (!isStaticAsset) {
                res.setHeader("Cache-Control", "no-store, no-cache, must-revalidate, max-age=0");
                res.setHeader("Pragma", "no-cache");
                try {
                    req.setAttribute("bankName", settingDAO.getValue("bank_name", "Apex Trust Bank"));
                } catch (SQLException ex) {
                    req.setAttribute("bankName", "Apex Trust Bank");
                }
            }
        }

        chain.doFilter(request, response);
    }
}
