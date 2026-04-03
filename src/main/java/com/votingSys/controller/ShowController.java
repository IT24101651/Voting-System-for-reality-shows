package com.votingSys.controller;

import com.votingSys.model.Show;
import com.votingSys.model.Contestant;
import com.votingSys.model.Advertisement;
import com.votingSys.model.Winner;
import com.votingSys.service.ShowService;
import com.votingSys.service.ContestantService;
import com.votingSys.service.AdService;
import com.votingSys.service.WinnerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/shows")
public class ShowController {

    @Autowired
    private ShowService showService;

    @Autowired
    private ContestantService contestantService;

    @Autowired
    private AdService adService;

    @Autowired
    private WinnerService winnerService;

    @GetMapping
    public String listShows(Model model) {
        try {
            List<Show> activeShows = showService.getActiveShows();
            model.addAttribute("shows", activeShows);
            return "shows/list";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error loading shows: " + e.getMessage());
            model.addAttribute("shows", java.util.Collections.emptyList());
            return "shows/list";
        }
    }

    @GetMapping("/{id}")
    public String showDetails(@PathVariable Long id, Model model, HttpSession session) {
        Show show = showService.getShowById(id)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        List<Contestant> contestants = contestantService.getContestantsByShowOrderByVotes(id);

        // Add ads for the page
        Optional<Advertisement> sidebarAd = adService.getRandomAdForPlacement(Advertisement.PlacementType.SIDEBAR);
        Optional<Advertisement> bannerAd = adService.getRandomAdForPlacement(Advertisement.PlacementType.BANNER_TOP);

        // Add winner information if show is completed
        Optional<Winner> winner = winnerService.getWinnerByShow(show);

        model.addAttribute("show", show);
        model.addAttribute("contestants", contestants);
        winner.ifPresent(w -> model.addAttribute("winner", w));
        sidebarAd.ifPresent(ad -> model.addAttribute("sidebarAd", ad));
        bannerAd.ifPresent(ad -> model.addAttribute("bannerAd", ad));

        return "shows/details";
    }

    @GetMapping("/{id}/vote")
    public String showVotingPage(@PathVariable Long id,
                                 @RequestParam(value = "contestant", required = false) Long highlightContestantId,
                                 Model model, HttpSession session) {
        Show show = showService.getShowById(id)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        List<Contestant> activeContestants = contestantService.getActiveContestantsByShow(id);

        // Add voting modal ad
        Optional<Advertisement> votingAd = adService.getRandomAdForPlacement(Advertisement.PlacementType.VOTING_MODAL);

        model.addAttribute("show", show);
        model.addAttribute("contestants", activeContestants);
        model.addAttribute("highlightContestantId", highlightContestantId);
        votingAd.ifPresent(ad -> model.addAttribute("votingAd", ad));

        return "shows/vote";
    }

    // Admin endpoints
    @GetMapping("/admin/create")
    public String showCreateForm(Model model) {
        model.addAttribute("show", new Show());
        return "admin/shows/create";
    }

    @PostMapping("/admin/create")
    public String createShow(@ModelAttribute Show show, RedirectAttributes redirectAttributes) {
        try {
            showService.createShow(show.getTitle(), show.getDescription());
            redirectAttributes.addFlashAttribute("success", "Show created successfully!");
            return "redirect:/admin/shows";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/shows/admin/create";
        }
    }

    @GetMapping("/admin")
    public String adminShowList(Model model) {
        List<Show> allShows = showService.getAllShows();
        model.addAttribute("shows", allShows);
        return "admin/shows/list";
    }

    @PostMapping("/admin/{id}/complete")
    public String completeShow(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            showService.completeShow(id);
            redirectAttributes.addFlashAttribute("success", "Show marked as completed!");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/shows";
    }
}
