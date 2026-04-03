package com.votingSys.controller;

import com.votingSys.service.EmailNotificationService;
import com.votingSys.service.EmailService;
import com.votingSys.service.UserService;
import com.votingSys.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/email")
public class EmailTestController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private EmailNotificationService emailNotificationService;

    @Autowired
    private UserService userService;

    @GetMapping("/test")
    public String showEmailTestPage() {
        return "admin/email-test";
    }

    @PostMapping("/send-test")
    public String sendTestEmail(@RequestParam String email,
                                RedirectAttributes redirectAttributes) {
        try {
            emailNotificationService.sendTestEmail(email);
            redirectAttributes.addFlashAttribute("success", "Test email sent to " + email);
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to send test email: " + e.getMessage());
        }
        return "redirect:/admin/email/test";
    }

    @PostMapping("/send-welcome")
    public String sendWelcomeEmail(@RequestParam String username,
                                   RedirectAttributes redirectAttributes) {
        try {
            User user = userService.findByUsername(username).orElse(null);
            if (user != null) {
                emailService.sendWelcomeEmail(user);
                redirectAttributes.addFlashAttribute("success", "Welcome email sent to " + user.getEmail());
            } else {
                redirectAttributes.addFlashAttribute("error", "User not found: " + username);
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to send welcome email: " + e.getMessage());
        }
        return "redirect:/admin/email/test";
    }

}
