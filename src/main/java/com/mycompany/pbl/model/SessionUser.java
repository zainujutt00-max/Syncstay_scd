package com.mycompany.pbl.model;

import java.io.Serializable;

public class SessionUser implements Serializable {
    private final UserRole role;
    private final String userId;
    private final String displayName;
    private final String email;

    public SessionUser(UserRole role, String userId, String displayName, String email) {
        this.role = role;
        this.userId = userId;
        this.displayName = displayName;
        this.email = email;
    }

    public UserRole getRole() {
        return role;
    }

    public String getUserId() {
        return userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getEmail() {
        return email;
    }
}
