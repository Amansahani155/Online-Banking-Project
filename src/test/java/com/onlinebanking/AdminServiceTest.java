package com.onlinebanking;

import com.onlinebanking.dao.UserDAO;
import com.onlinebanking.model.BankAccount;
import com.onlinebanking.model.DashboardStats;
import com.onlinebanking.model.ServiceResult;
import com.onlinebanking.model.User;
import com.onlinebanking.service.AdminService;
import com.onlinebanking.service.BankingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AdminServiceTest {

    private AdminService adminService;
    private BankingService bankingService;
    private UserDAO userDAO;
    private User adminUser;

    @BeforeEach
    void setUp() throws SQLException {
        TestDatabaseHelper.initCleanDatabase();
        adminService = new AdminService();
        bankingService = new BankingService();
        userDAO = new UserDAO();
        adminUser = userDAO.findByUsername("admin").orElseThrow();
    }

    @Test
    void adminCanCreateUpdateAndDeleteCustomerAccountsSafely() {
        ServiceResult<User> created = adminService.createUser(
                "emma", "Emma@2026", "Emma Watson", "emma@example.com",
                "+1-555-0155", "900 Elm Ave", "CUSTOMER", "SAVINGS", new BigDecimal("1000.00"));
        assertTrue(created.isSuccess(), created.getMessage());

        User emma = created.getData();
        List<BankAccount> emmaAccounts = bankingService.getUserAccounts(emma.getUserId());
        assertEquals(1, emmaAccounts.size());
        assertEquals(new BigDecimal("1000.00"), emmaAccounts.get(0).getBalance());

        // Admin cannot delete themselves or lock the last admin
        assertFalse(adminService.deleteUser(adminUser.getUserId(), adminUser.getUserId()).isSuccess());
        assertFalse(adminService.updateUser(
                adminUser.getUserId(), adminUser.getUserId(),
                adminUser.getFullName(), adminUser.getEmail(),
                adminUser.getPhone(), adminUser.getAddress(),
                "CUSTOMER", "ACTIVE").isSuccess());

        // Admin can update and delete customer
        assertTrue(adminService.updateUser(
                adminUser.getUserId(), emma.getUserId(),
                "Emma W. Updated", "emma@example.com", "+1-555-0155", "900 Elm Ave",
                "CUSTOMER", "LOCKED").isSuccess());
        assertTrue(adminService.deleteUser(adminUser.getUserId(), emma.getUserId()).isSuccess());
    }

    @Test
    void adminDashboardStatsAndSystemSettingsWorkCorrectly() {
        DashboardStats stats = adminService.getDashboardStats();
        assertTrue(stats.getTotalCustomers() >= 2);
        assertTrue(stats.getTotalAccounts() >= 4);
        assertTrue(stats.getTotalBalance().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(stats.getTotalTransactions() >= 6);

        assertFalse(adminService.updateSettings(Map.of("max_transfer_limit", "-10"), "admin").isSuccess());
        assertTrue(adminService.updateSettings(Map.of("max_transfer_limit", "30000.00"), "admin").isSuccess());
        assertEquals("30000.00", adminService.getSettingsMap().get("max_transfer_limit"));
    }
}
