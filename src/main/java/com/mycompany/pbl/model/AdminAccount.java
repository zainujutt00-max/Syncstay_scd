package com.mycompany.pbl.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "admins")
public class AdminAccount {
    @Id
    @Column(name = "admin_id")
    private Long adminId;

    @jakarta.persistence.Transient
    private String adminIdLegacy;


    private String email;
    private String password;
    private String displayName;
    private String hostelSide;
    @Column(name = "approved", nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean approved = false;

    private String managedByOwnerId;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isAccountBlocked;
    private String blockReason;
    private String blockedAt;

    public AdminAccount() {}

    public AdminAccount(Long adminId, String email, String password, String displayName) {
        this.adminId = adminId;
        this.email = email;
        this.password = password;
        this.displayName = displayName;
        this.approved = false;
    }

    public AdminAccount(String adminId, String email, String password, String displayName, boolean approved) {
        this.adminIdLegacy = adminId;
        this.adminId = null;
        this.email = email;
        this.password = password;
        this.displayName = displayName;
        this.approved = approved;
    }


    public AdminAccount(String adminId, String email, String password, String displayName) {
        this.adminIdLegacy = adminId;
        this.adminId = null;
        this.email = email;
        this.password = password;
        this.displayName = displayName;
        this.approved = false;
    }






    public Long getAdminId() {
        if (adminId != null) {
            return adminId;
        }
        if (adminIdLegacy == null) {
            return null;
        }
        try {
            return Long.parseLong(adminIdLegacy);
        } catch (Exception e) {
            return (long) Math.abs(adminIdLegacy.hashCode());
        }
    }

    public String getLegacyAdminId() {
        if (adminIdLegacy != null) {
            return adminIdLegacy;
        }
        return adminId != null ? String.valueOf(adminId) : null;
    }



    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getHostelSide() {
        return hostelSide;
    }

    public void setHostelSide(String hostelSide) {
        this.hostelSide = hostelSide;
    }

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
    }

    public String getManagedByOwnerId() { return managedByOwnerId; }
    public void setManagedByOwnerId(String managedByOwnerId) { this.managedByOwnerId = managedByOwnerId; }
    public boolean isAccountBlocked() { return isAccountBlocked; }
    public void setAccountBlocked(boolean accountBlocked) { isAccountBlocked = accountBlocked; }
    public String getBlockReason() { return blockReason; }
    public void setBlockReason(String blockReason) { this.blockReason = blockReason; }
    public String getBlockedAt() { return blockedAt; }
    public void setBlockedAt(String blockedAt) { this.blockedAt = blockedAt; }
}
