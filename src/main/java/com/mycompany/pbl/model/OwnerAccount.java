package com.mycompany.pbl.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "owners")
public class OwnerAccount {
    @Id
    @Column(name = "owner_id", length = 64)
    private String ownerId;
    private String email;
    private String password;
    private String displayName;
    private boolean createdByAdmin;
    @Column(nullable = false, columnDefinition = "BOOLEAN DEFAULT FALSE")
    private boolean isAccountBlocked;
    private String blockReason;
    private String blockedAt;

    public OwnerAccount() {
    }

    public OwnerAccount(String ownerId, String email, String password, String displayName) {
        this.ownerId = ownerId;
        this.email = email;
        this.password = password;
        this.displayName = displayName;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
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

    public boolean isCreatedByAdmin() { return createdByAdmin; }
    public void setCreatedByAdmin(boolean createdByAdmin) { this.createdByAdmin = createdByAdmin; }
    public boolean isAccountBlocked() { return isAccountBlocked; }
    public void setAccountBlocked(boolean accountBlocked) { isAccountBlocked = accountBlocked; }
    public String getBlockReason() { return blockReason; }
    public void setBlockReason(String blockReason) { this.blockReason = blockReason; }
    public String getBlockedAt() { return blockedAt; }
    public void setBlockedAt(String blockedAt) { this.blockedAt = blockedAt; }
}
