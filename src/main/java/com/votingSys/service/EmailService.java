package com.votingSys.service;

import com.votingSys.model.User;
import com.votingSys.model.Show;
import com.votingSys.model.Contestant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private TemplateEngine templateEngine;

    @Value("${app.mail.from}")
    private String fromEmail;

    @Value("${app.mail.enabled:false}")
    private boolean emailEnabled;

    public void sendWelcomeEmail(User user) {
        if (!emailEnabled) {
            System.out.println("📧 Email disabled - Would send welcome email to: " + user.getEmail());
            return;
        }

        try {
            Context context = new Context();
            context.setVariable("user", user);
            context.setVariable("loginUrl", "http://localhost:8080/auth/login");

            String htmlContent = templateEngine.process("email/welcome", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("Welcome to VotingSys! 🎉");
            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("✅ Welcome email sent to: " + user.getEmail());

        } catch (MessagingException e) {
            System.err.println("❌ Failed to send welcome email: " + e.getMessage());
        }
    }


    public void sendShowResultsEmail(User user, Show show, Contestant winner) {
        if (!emailEnabled) {
            System.out.println("📧 Email disabled - Would send results email to: " + user.getEmail());
            return;
        }

        try {
            Context context = new Context();
            context.setVariable("user", user);
            context.setVariable("show", show);
            context.setVariable("winner", winner);
            context.setVariable("showsUrl", "http://localhost:8080/shows");

            String htmlContent = templateEngine.process("email/show-results", context);

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(user.getEmail());
            helper.setSubject("🏆 " + show.getTitle() + " Results Are In!");
            helper.setText(htmlContent, true);

            mailSender.send(message);
            System.out.println("✅ Results email sent to: " + user.getEmail());

        } catch (MessagingException e) {
            System.err.println("❌ Failed to send results email: " + e.getMessage());
        }
    }

    public void sendSimpleEmail(String to, String subject, String text) {
        if (!emailEnabled) {
            System.out.println("📧 Email disabled - Would send to: " + to + " Subject: " + subject);
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(text);

            mailSender.send(message);
            System.out.println("✅ Simple email sent to: " + to);

        } catch (Exception e) {
            System.err.println("❌ Failed to send email: " + e.getMessage());
        }
    }

}
