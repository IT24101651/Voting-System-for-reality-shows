package com.votingSys.config;

import com.votingSys.model.User;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class GlobalControllerAdvice {

    @ModelAttribute
    public void addSessionAttributesToModel(Model model, HttpSession session) {
        // Add session attributes to model so they're available in all Thymeleaf templates
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        Long userId = (Long) session.getAttribute("userId");
        User.Role userRole = (User.Role) session.getAttribute("userRole");

        if (loggedInUser != null) {
            model.addAttribute("loggedInUser", loggedInUser);
            model.addAttribute("userId", userId);
            model.addAttribute("userRole", userRole);
            model.addAttribute("isLoggedIn", true);
        } else {
            model.addAttribute("isLoggedIn", false);
        }

        // Add session object itself for backward compatibility
        model.addAttribute("session", session);
    }
}
