package com.mycompany.pbl.config;

import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.mycompany.pbl.model.SessionUser;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class SessionUserAdvice {

    @ModelAttribute("user")
    public SessionUser sessionUser(HttpSession session) {
        if (session == null) {
            return null;
        }
        return (SessionUser) session.getAttribute(WebConfig.SESSION_USER);
    }
}
