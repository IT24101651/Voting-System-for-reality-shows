package com.votingSys.service;

import com.votingSys.model.Winner;
import com.votingSys.model.Show;
import com.votingSys.model.Contestant;
import com.votingSys.model.User;
import com.votingSys.repository.WinnerRepository;
import com.votingSys.repository.ContestantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class WinnerService {

    @Autowired
    private WinnerRepository winnerRepository;

    @Autowired
    private ContestantRepository contestantRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private UserService userService;

    /**
     * Calculate and announce winner for a show
     */
    @Transactional
    public Winner calculateAndAnnounceWinner(Show show) {
        // Check if winner already exists
        if (winnerRepository.existsByShow(show)) {
            System.out.println("🏆 Winner already announced for show: " + show.getTitle());
            return winnerRepository.findByShow(show).orElse(null);
        }

        // Get all contestants for the show
        List<Contestant> contestants = contestantRepository.findByShowIdAndIsActive(show.getId(), true);

        if (contestants.isEmpty()) {
            System.out.println("❌ No active contestants found for show: " + show.getTitle());
            return null;
        }

        // Find contestant with highest votes
        Contestant winner = contestants.stream()
                .max((c1, c2) -> Long.compare(c1.getVoteCount(), c2.getVoteCount()))
                .orElse(null);

        if (winner == null) {
            System.out.println("❌ Could not determine winner for show: " + show.getTitle());
            return null;
        }

        // Calculate total votes
        long totalVotes = contestants.stream()
                .mapToLong(Contestant::getVoteCount)
                .sum();

        // Calculate winning percentage
        double winningPercentage = totalVotes > 0 ?
                (double) winner.getVoteCount().longValue() / totalVotes * 100 : 0.0;

        // Create winner record
        Winner winnerRecord = new Winner();
        winnerRecord.setShow(show);
        winnerRecord.setContestant(winner);
        winnerRecord.setWinningVotes(winner.getVoteCount().intValue());
        winnerRecord.setTotalVotes((int) totalVotes);
        winnerRecord.setWinningPercentage(winningPercentage);
        winnerRecord.setAnnouncementMethod("AUTOMATIC");
        winnerRecord.setAnnouncedAt(LocalDateTime.now());

        // Save winner record
        Winner savedWinner = winnerRepository.save(winnerRecord);

        // Log the announcement
        System.out.println("🏆 WINNER ANNOUNCED for " + show.getTitle() + ":");
        System.out.println("   Winner: " + winner.getName());
        System.out.println("   Votes: " + winner.getVoteCount() + " (" + String.format("%.1f", winningPercentage) + "%)");
        System.out.println("   Total Votes: " + totalVotes);

        // Send winner announcement emails
        sendWinnerAnnouncementEmails(savedWinner);

        return savedWinner;
    }

    /**
     * Send winner announcement emails to all users
     */
    private void sendWinnerAnnouncementEmails(Winner winner) {
        try {
            List<User> activeUsers = userService.getAllUsers().stream()
                    .filter(user -> user.getIsActive())
                    .collect(Collectors.toList());

            System.out.println("📧 Sending winner announcement emails to " + activeUsers.size() + " users");

            for (User user : activeUsers) {
                try {
                    emailService.sendShowResultsEmail(user, winner.getShow(), winner.getContestant());
                    Thread.sleep(100); // Small delay between emails
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    System.err.println("❌ Failed to send winner email to " + user.getEmail() + ": " + e.getMessage());
                }
            }

            System.out.println("✅ Winner announcement emails sent successfully");

        } catch (Exception e) {
            System.err.println("❌ Error sending winner announcement emails: " + e.getMessage());
        }
    }

    /**
     * Get winner for a show
     */
    public Optional<Winner> getWinnerByShow(Show show) {
        return winnerRepository.findByShow(show);
    }

    /**
     * Get winner by show ID
     */
    public Optional<Winner> getWinnerByShowId(Long showId) {
        return winnerRepository.findByShowId(showId);
    }

    /**
     * Get all winners
     */
    public List<Winner> getAllWinners() {
        return winnerRepository.findAllByOrderByAnnouncedAtDesc();
    }

    /**
     * Get recent winners
     */
    public List<Winner> getRecentWinners() {
        return winnerRepository.findRecentWinners();
    }

    /**
     * Check if show has winner
     */
    public boolean hasWinner(Show show) {
        return winnerRepository.existsByShow(show);
    }

    /**
     * Manual winner announcement (for admin use)
     */
    @Transactional
    public Winner announceWinnerManually(Show show, Contestant contestant) {
        // Check if winner already exists
        if (winnerRepository.existsByShow(show)) {
            throw new RuntimeException("Winner already announced for this show");
        }

        // Get all contestants for total vote calculation
        List<Contestant> contestants = contestantRepository.findByShowIdAndIsActive(show.getId(), true);
        long totalVotes = contestants.stream()
                .mapToLong(Contestant::getVoteCount)
                .sum();

        double winningPercentage = totalVotes > 0 ?
                (double) contestant.getVoteCount().longValue() / totalVotes * 100 : 0.0;

        // Create winner record
        Winner winnerRecord = new Winner();
        winnerRecord.setShow(show);
        winnerRecord.setContestant(contestant);
        winnerRecord.setWinningVotes(contestant.getVoteCount().intValue());
        winnerRecord.setTotalVotes((int) totalVotes);
        winnerRecord.setWinningPercentage(winningPercentage);
        winnerRecord.setAnnouncementMethod("MANUAL");
        winnerRecord.setAnnouncedAt(LocalDateTime.now());

        Winner savedWinner = winnerRepository.save(winnerRecord);

        // Send announcement emails
        sendWinnerAnnouncementEmails(savedWinner);

        return savedWinner;
    }
}
