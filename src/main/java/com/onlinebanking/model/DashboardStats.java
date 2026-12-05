package com.onlinebanking.model;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Aggregated operational statistics for the Admin dashboard and reports.
 */
public class DashboardStats {

    private long totalCustomers;
    private long activeCustomers;
    private long totalAccounts;
    private long activeAccounts;
    private BigDecimal totalBalance = BigDecimal.ZERO;
    private BigDecimal totalCheckingBalance = BigDecimal.ZERO;
    private BigDecimal totalSavingsBalance = BigDecimal.ZERO;
    private BigDecimal totalDepositVolume = BigDecimal.ZERO;
    private BigDecimal totalWithdrawalVolume = BigDecimal.ZERO;
    private BigDecimal totalTransferVolume = BigDecimal.ZERO;
    private long totalTransactions;
    private Map<String, Long> transactionCountsByType = new LinkedHashMap<>();
    private Map<String, BigDecimal> transactionVolumesByType = new LinkedHashMap<>();

    public long getTotalCustomers() {
        return totalCustomers;
    }

    public void setTotalCustomers(long totalCustomers) {
        this.totalCustomers = totalCustomers;
    }

    public long getActiveCustomers() {
        return activeCustomers;
    }

    public void setActiveCustomers(long activeCustomers) {
        this.activeCustomers = activeCustomers;
    }

    public long getTotalAccounts() {
        return totalAccounts;
    }

    public void setTotalAccounts(long totalAccounts) {
        this.totalAccounts = totalAccounts;
    }

    public long getActiveAccounts() {
        return activeAccounts;
    }

    public void setActiveAccounts(long activeAccounts) {
        this.activeAccounts = activeAccounts;
    }

    public BigDecimal getTotalBalance() {
        return totalBalance;
    }

    public void setTotalBalance(BigDecimal totalBalance) {
        this.totalBalance = totalBalance;
    }

    public BigDecimal getTotalCheckingBalance() {
        return totalCheckingBalance;
    }

    public void setTotalCheckingBalance(BigDecimal totalCheckingBalance) {
        this.totalCheckingBalance = totalCheckingBalance;
    }

    public BigDecimal getTotalSavingsBalance() {
        return totalSavingsBalance;
    }

    public void setTotalSavingsBalance(BigDecimal totalSavingsBalance) {
        this.totalSavingsBalance = totalSavingsBalance;
    }

    public BigDecimal getTotalDepositVolume() {
        return totalDepositVolume;
    }

    public void setTotalDepositVolume(BigDecimal totalDepositVolume) {
        this.totalDepositVolume = totalDepositVolume;
    }

    public BigDecimal getTotalWithdrawalVolume() {
        return totalWithdrawalVolume;
    }

    public void setTotalWithdrawalVolume(BigDecimal totalWithdrawalVolume) {
        this.totalWithdrawalVolume = totalWithdrawalVolume;
    }

    public BigDecimal getTotalTransferVolume() {
        return totalTransferVolume;
    }

    public void setTotalTransferVolume(BigDecimal totalTransferVolume) {
        this.totalTransferVolume = totalTransferVolume;
    }

    public long getTotalTransactions() {
        return totalTransactions;
    }

    public void setTotalTransactions(long totalTransactions) {
        this.totalTransactions = totalTransactions;
    }

    public Map<String, Long> getTransactionCountsByType() {
        return transactionCountsByType;
    }

    public void setTransactionCountsByType(Map<String, Long> transactionCountsByType) {
        this.transactionCountsByType = transactionCountsByType;
    }

    public Map<String, BigDecimal> getTransactionVolumesByType() {
        return transactionVolumesByType;
    }

    public void setTransactionVolumesByType(Map<String, BigDecimal> transactionVolumesByType) {
        this.transactionVolumesByType = transactionVolumesByType;
    }
}
