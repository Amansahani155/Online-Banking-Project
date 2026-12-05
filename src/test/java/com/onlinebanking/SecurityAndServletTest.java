package com.onlinebanking;

import com.onlinebanking.filter.AdminFilter;
import com.onlinebanking.filter.AuthFilter;
import com.onlinebanking.filter.CsrfFilter;
import com.onlinebanking.filter.CustomerFilter;
import com.onlinebanking.util.CsrfUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.mockito.Mockito.*;

class SecurityAndServletTest {

    @BeforeEach
    void setUp() throws SQLException {
        TestDatabaseHelper.initCleanDatabase();
    }

    @Test
    void authFilterRedirectsUnauthenticatedRequestsToLogin() throws Exception {
        AuthFilter filter = new AuthFilter();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getSession(false)).thenReturn(null);
        when(req.getContextPath()).thenReturn("/OnlineBanking");

        filter.doFilter(req, res, chain);

        verify(res).sendRedirect("/OnlineBanking/login?auth=required");
        verify(chain, never()).doFilter(req, res);
    }

    @Test
    void adminFilterBlocksCustomerRoleWith403() throws Exception {
        AdminFilter filter = new AdminFilter();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("CUSTOMER");
        when(req.getRequestDispatcher("/WEB-INF/jsp/common/access-denied.jsp")).thenReturn(dispatcher);

        filter.doFilter(req, res, chain);

        verify(res).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(dispatcher).forward(req, res);
        verify(chain, never()).doFilter(req, res);
    }

    @Test
    void customerFilterBlocksAdminRoleFromCustomerPortalWith403() throws Exception {
        CustomerFilter filter = new CustomerFilter();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute("role")).thenReturn("ADMIN");
        when(req.getRequestDispatcher("/WEB-INF/jsp/common/access-denied.jsp")).thenReturn(dispatcher);

        filter.doFilter(req, res, chain);

        verify(res).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(dispatcher).forward(req, res);
        verify(chain, never()).doFilter(req, res);
    }

    @Test
    void csrfFilterRejectsPostWithoutValidTokenAndAllowsValidToken() throws Exception {
        CsrfFilter filter = new CsrfFilter();
        HttpServletRequest req = mock(HttpServletRequest.class);
        HttpServletResponse res = mock(HttpServletResponse.class);
        HttpSession session = mock(HttpSession.class);
        RequestDispatcher dispatcher = mock(RequestDispatcher.class);
        FilterChain chain = mock(FilterChain.class);

        when(req.getRequestURI()).thenReturn("/OnlineBanking/customer/deposit");
        when(req.getContextPath()).thenReturn("/OnlineBanking");
        when(req.getMethod()).thenReturn("POST");
        when(req.getSession(false)).thenReturn(session);
        when(session.getAttribute(CsrfUtil.CSRF_SESSION_ATTR)).thenReturn("expected-token-123");
        when(req.getParameter(CsrfUtil.CSRF_PARAM_NAME)).thenReturn("wrong-token");
        when(req.getRequestDispatcher("/WEB-INF/jsp/common/access-denied.jsp")).thenReturn(dispatcher);

        filter.doFilter(req, res, chain);

        verify(res).setStatus(HttpServletResponse.SC_FORBIDDEN);
        verify(dispatcher).forward(req, res);
        verify(chain, never()).doFilter(req, res);

        // Now test valid token
        when(req.getParameter(CsrfUtil.CSRF_PARAM_NAME)).thenReturn("expected-token-123");
        filter.doFilter(req, res, chain);
        verify(chain, times(1)).doFilter(req, res);
    }
}
