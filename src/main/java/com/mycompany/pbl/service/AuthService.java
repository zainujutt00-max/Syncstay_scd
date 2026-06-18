package com.mycompany.pbl.service;

import com.mycompany.pbl.utility.ValidationUtil;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public String adminIdFromEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "admin";
        }
        return email.substring(0, email.indexOf('@')).toLowerCase().replace(".", "");
    }

    public boolean validateStudentSignup(String email, String password) {
        return ValidationUtil.isValidStudentEmail(email) && ValidationUtil.isValidPassword(password);
    }

    public boolean validateAdminSignup(String email, String password) {
        return ValidationUtil.isValidAdminEmail(email) && ValidationUtil.isValidPassword(password);
    }

    public boolean validateLoginCredentials(String email, String password) {
        return !ValidationUtil.isBlank(email) && !ValidationUtil.isBlank(password);
    }
}
