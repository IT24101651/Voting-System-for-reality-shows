package com.votingSys.service;

import com.votingSys.model.Show;
import com.votingSys.model.Winner;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AutoWinnerAnnouncementService {

    @Autowired
    private ShowService showService;

    @Autowired
    private WinnerService winnerService;

    /**
     * Check for completed shows and announce winners automatically
     * Runs every 5 minutes
     */
    @Scheduled(fixedRate = 300000) // 5 minutes = 300,000 milliseconds
    public void checkAndAnnounceWinners() {
        try {
            // Get all completed shows
            List<Show> completedShows = showService.getCompletedShows();

            if (completedShows.isEmpty()) {
                return; // No completed shows to process
            }

            System.out.println("🔍 Checking " + completedShows.size() + " completed shows for winner announcements...");

            int announcedCount = 0;

            for (Show show : completedShows) {
                try {
                    // Check if winner already announced
                    if (!winnerService.hasWinner(show)) {
                        // Calculate and announce winner
                        Winner winner = winnerService.calculateAndAnnounceWinner(show);

                        if (winner != null) {
                            announcedCount++;
                            System.out.println("🎉 NEW WINNER ANNOUNCED: " + winner.getContestant().getName() +
                                    " won " + show.getTitle() + " with " + winner.getWinningVotes() + " votes!");
                        }
                    }
                } catch (Exception e) {
                    System.err.println("❌ Error processing show " + show.getTitle() + ": " + e.getMessage());
                }
            }

            if (announcedCount > 0) {
                System.out.println("✅ Announced " + announcedCount + " new winners automatically");
            }

        } catch (Exception e) {
            System.err.println("❌ Error in automatic winner announcement service: " + e.getMessage());
        }
    }

    /**
     * Manual trigger for winner announcements (for testing/admin use)
     */
    public void triggerWinnerAnnouncementsNow() {
        System.out.println("🔄 Manually triggering winner announcements...");
        checkAndAnnounceWinners();
    }
}
