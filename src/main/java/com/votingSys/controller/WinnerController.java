package com.votingSys.controller;

import com.votingSys.model.Winner;
import com.votingSys.model.Show;
import com.votingSys.model.Contestant;
import com.votingSys.service.WinnerService;
import com.votingSys.service.ShowService;
import com.votingSys.service.ContestantService;
import com.votingSys.service.AutoWinnerAnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/admin/winners")
public class WinnerController {

    @Autowired
    private WinnerService winnerService;

    @Autowired
    private ShowService showService;

    @Autowired
    private ContestantService contestantService;

    @Autowired
    private AutoWinnerAnnouncementService autoWinnerAnnouncementService;

    /**
     * Display winners management page
     */
    @GetMapping
    public String winnersPage(Model model) {
        List<Winner> winners = winnerService.getAllWinners();
        List<Show> completedShows = showService.getCompletedShows();

        // Filter shows that don't have winners yet
        List<Show> showsWithoutWinners = completedShows.stream()
                .filter(show -> !winnerService.hasWinner(show))
                .toList();

        model.addAttribute("winners", winners);
        model.addAttribute("showsWithoutWinners", showsWithoutWinners);
        model.addAttribute("completedShows", completedShows);

        return "admin/winners";
    }

    /**
     * Manually announce winner for a show
     */
    @PostMapping("/announce/{showId}")
    public String announceWinner(@PathVariable Long showId,
                                 @RequestParam Long contestantId,
                                 RedirectAttributes redirectAttributes) {
        try {
            Optional<Show> showOpt = showService.getShowById(showId);
            Optional<Contestant> contestantOpt = contestantService.getContestantById(contestantId);

            if (showOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Show not found");
                return "redirect:/admin/winners";
            }

            if (contestantOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Contestant not found");
                return "redirect:/admin/winners";
            }

            Show show = showOpt.get();
            Contestant contestant = contestantOpt.get();

            // Check if show is completed
            if (show.getStatus() != Show.Status.COMPLETED) {
                redirectAttributes.addFlashAttribute("error", "Show must be completed before announcing winner");
                return "redirect:/admin/winners";
            }

            Winner winner = winnerService.announceWinnerManually(show, contestant);

            redirectAttributes.addFlashAttribute("success",
                    "Winner announced successfully! " + contestant.getName() +
                            " won " + show.getTitle() + " with " + winner.getWinningVotes() + " votes.");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error announcing winner: " + e.getMessage());
        }

        return "redirect:/admin/winners";
    }

    /**
     * Trigger automatic winner announcements
     */
    @PostMapping("/trigger-auto")
    public String triggerAutoAnnouncements(RedirectAttributes redirectAttributes) {
        try {
            autoWinnerAnnouncementService.triggerWinnerAnnouncementsNow();
            redirectAttributes.addFlashAttribute("success", "Automatic winner announcements triggered successfully");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error triggering announcements: " + e.getMessage());
        }

        return "redirect:/admin/winners";
    }

    /**
     * Get contestants for a show (AJAX endpoint)
     */
    @GetMapping("/show/{showId}/contestants")
    @ResponseBody
    public List<Contestant> getShowContestants(@PathVariable Long showId) {
        return contestantService.getActiveContestantsByShow(showId);
    }

    /**
     * API endpoint to get winner details
     */
    @GetMapping("/api/{showId}")
    @ResponseBody
    public Winner getWinnerByShow(@PathVariable Long showId) {
        return winnerService.getWinnerByShowId(showId).orElse(null);
    }
}
