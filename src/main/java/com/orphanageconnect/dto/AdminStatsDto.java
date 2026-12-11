package com.orphanageconnect.dto;

public class AdminStatsDto {

    private long totalUsers;
    private long totalApprovedOrphanages;
    private long pendingRequests;
    private long rejectedRequests;

    public AdminStatsDto() {
    }

    public AdminStatsDto(long totalUsers, long totalApprovedOrphanages, long pendingRequests, long rejectedRequests) {
        this.totalUsers = totalUsers;
        this.totalApprovedOrphanages = totalApprovedOrphanages;
        this.pendingRequests = pendingRequests;
        this.rejectedRequests = rejectedRequests;
    }

    public long getTotalUsers() {
        return totalUsers;
    }

    public void setTotalUsers(long totalUsers) {
        this.totalUsers = totalUsers;
    }

    public long getTotalApprovedOrphanages() {
        return totalApprovedOrphanages;
    }

    public void setTotalApprovedOrphanages(long totalApprovedOrphanages) {
        this.totalApprovedOrphanages = totalApprovedOrphanages;
    }

    public long getPendingRequests() {
        return pendingRequests;
    }

    public void setPendingRequests(long pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    public long getRejectedRequests() {
        return rejectedRequests;
    }

    public void setRejectedRequests(long rejectedRequests) {
        this.rejectedRequests = rejectedRequests;
    }
}
