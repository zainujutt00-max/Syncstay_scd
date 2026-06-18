package com.mycompany.pbl.controller;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
public class CustomErrorController implements ErrorController {

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request, Model model) {
        Object statusCode = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
        int status = HttpStatus.INTERNAL_SERVER_ERROR.value();
        if (statusCode != null) {
            try {
                status = Integer.parseInt(statusCode.toString());
            } catch (NumberFormatException ignored) {
            }
        }
        model.addAttribute("status", status);
        if (status == HttpStatus.NOT_FOUND.value()) {
            model.addAttribute("message", "Page not found. Check the URL or use the menu links.");
        } else if (status == HttpStatus.METHOD_NOT_ALLOWED.value()) {
            model.addAttribute("message", "This action does not support that request method. Use the app buttons instead of refreshing a form.");
        } else {
            model.addAttribute("message", "An unexpected error occurred. Please try again.");
        }
        return "error";
    }
}
