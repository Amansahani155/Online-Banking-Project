package com.onlinebanking.servlet;

import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.SystemSetting;
import com.onlinebanking.service.AdminService;
import com.onlinebanking.util.ServletHelper;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages global banking parameters and system settings.
 */
@WebServlet("/admin/settings")
public class SystemSettingsServlet extends HttpServlet {

    private final AdminService adminService = new AdminService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        ServletHelper.consumeFlashMessages(req);
        List<SystemSetting> settings = adminService.listSettings();
        req.setAttribute("settings", settings);
        req.setAttribute("activeNav", "admin-settings");
        req.getRequestDispatcher("/WEB-INF/jsp/admin/system-settings.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String adminUsername = ServletHelper.getSessionUsername(req);
        List<SystemSetting> existingSettings = adminService.listSettings();

        Map<String, String> updates = new LinkedHashMap<>();
        for (SystemSetting setting : existingSettings) {
            String paramVal = req.getParameter("setting_" + setting.getSettingKey());
            if (paramVal != null) {
                updates.put(setting.getSettingKey(), paramVal);
            }
        }

        ServiceResult<Void> result = adminService.updateSettings(updates, adminUsername);
        if (result.isSuccess()) {
            ServletHelper.setFlashSuccess(req, result.getMessage());
        } else {
            ServletHelper.setFlashError(req, result.getMessage());
        }
        res.sendRedirect(req.getContextPath() + "/admin/settings");
    }
}
