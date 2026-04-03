package com.votingSys.service;

import com.votingSys.model.User;
import com.votingSys.model.Show;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailNotificationService {

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserService userService;


    /**
     * Send show results to all users who voted in that show
     */
    public void sendShowResults(Show show, User winner) {
        try {
            // Get all users who voted in this show
            List<User> voters = userService.getAllUsers().stream()
                    .filter(User::getIsActive)
                    .toList(); // For now, send to all active users

            System.out.println("📧 Sending show results to " + voters.size() + " users for show: " + show.getTitle());

            for (User user : voters) {
                try {
                    emailService.sendShowResultsEmail(user, show, null); // Will need to get winner contestant
                    Thread.sleep(150); // Small delay between emails
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }

        } catch (Exception e) {
            System.err.println("❌ Error sending show results: " + e.getMessage());
        }
    }

    /**
     * Send test email to verify email configuration
     */
    public void sendTestEmail(String toEmail) {
        try {
            emailService.sendSimpleEmail(
                    toEmail,
                    "🧪 VotingSys Email Test",
                    "This is a test email from VotingSys. If you received this, email configuration is working correctly!\n\n" +
                            "Best regards,\nThe VotingSys Team"
            );
            System.out.println("✅ Test email sent to: " + toEmail);
        } catch (Exception e) {
            System.err.println("❌ Failed to send test email: " + e.getMessage());
        }
    }
}
