package com.mycompany.pbl.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.mycompany.pbl.model.SessionUser;
import com.mycompany.pbl.model.UserRole;
import com.mycompany.pbl.service.AppStateService;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class StudentNavAdvice {

    private final AppStateService appState;

    public StudentNavAdvice(AppStateService appState) {
        this.appState = appState;
    }

    @ModelAttribute("pendingCount")
    public int pendingInboxCount(HttpSession session) {
        SessionUser user = session != null ? (SessionUser) session.getAttribute(WebConfig.SESSION_USER) : null;
        if (user != null && user.getRole() == UserRole.STUDENT) {
            return appState.countPendingInboxForStudent(user.getUserId());
        }
        return 0;
    }
}
