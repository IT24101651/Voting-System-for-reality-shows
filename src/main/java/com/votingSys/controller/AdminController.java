package com.votingSys.controller;

import com.votingSys.model.User;
import com.votingSys.model.Show;
import com.votingSys.model.Contestant;
import com.votingSys.model.Winner;
import com.votingSys.service.UserService;
import com.votingSys.service.ShowService;
import com.votingSys.service.ContestantService;
import com.votingSys.service.WinnerService;
import com.votingSys.service.AutoWinnerAnnouncementService;
import com.votingSys.repository.ContestantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ShowService showService;

    @Autowired
    private ContestantService contestantService;

    @Autowired
    private ContestantRepository contestantRepository;

    @Autowired
    private WinnerService winnerService;

    @Autowired
    private AutoWinnerAnnouncementService autoWinnerAnnouncementService;


    @GetMapping("/dashboard")
    public String adminDashboard(Model model, HttpSession session) {
        // Check if user is admin
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        // Get dashboard statistics
        List<Show> allShows = showService.getAllShows();
        List<User> allUsers = userService.getAllUsers();

        model.addAttribute("totalShows", allShows.size());
        model.addAttribute("totalUsers", allUsers.size());
        model.addAttribute("activeShows", allShows.stream()
                .filter(show -> show.getStatus() == Show.Status.ACTIVE)
                .count());

        return "admin/dashboard";
    }

    @GetMapping("/shows")
    public String manageShows(Model model, HttpSession session) {
        // Check if user is admin
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        List<Show> shows = showService.getAllShows();

        // Calculate contestant counts for each show
        Map<Long, Integer> contestantCounts = new HashMap<>();
        for (Show show : shows) {
            int count = contestantService.getContestantsByShow(show.getId()).size();
            contestantCounts.put(show.getId(), count);
        }

        model.addAttribute("shows", shows);
        model.addAttribute("contestantCounts", contestantCounts);
        return "admin/shows/list";
    }

    @GetMapping("/shows/{id}/edit")
    public String editShowForm(@PathVariable Long id, Model model, HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            Show show = showService.getShowById(id)
                    .orElseThrow(() -> new RuntimeException("Show not found"));

            // Calculate total votes for the show
            long totalVotes = 0L;
            int contestantCount = 0;
            try {
                totalVotes = contestantService.getTotalVotesForShow(id);
                contestantCount = contestantService.getContestantsByShow(id).size();
            } catch (Exception e) {
                // Handle any errors in calculation
                totalVotes = 0L;
                contestantCount = 0;
            }
            model.addAttribute("show", show);
            model.addAttribute("totalVotes", totalVotes);
            model.addAttribute("contestantCount", contestantCount);
            return "admin/shows/edit";

        } catch (Exception e) {
            // Log the error and redirect to shows list
            System.err.println("Error loading show edit form: " + e.getMessage());
            return "redirect:/admin/shows";
        }
    }

    @PostMapping("/shows/{id}/edit")
    public String updateShow(@PathVariable Long id,
                             @RequestParam String title,
                             @RequestParam String description,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            showService.updateShow(id, title, description);
            redirectAttributes.addFlashAttribute("success", "Show updated successfully!");
            return "redirect:/admin/shows";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/shows/" + id + "/edit";
        }
    }

    @PostMapping("/shows/{id}/complete")
    public String completeShow(@PathVariable Long id,
                               RedirectAttributes redirectAttributes,
                               HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            // Get the show
            Show show = showService.getShowById(id)
                    .orElseThrow(() -> new RuntimeException("Show not found"));

            // Check if show is already completed
            if (show.getStatus() == Show.Status.COMPLETED) {
                redirectAttributes.addFlashAttribute("error", "Show is already completed!");
                return "redirect:/admin/shows";
            }

            // Complete the show
            showService.completeShow(id);

            // Trigger automatic winner announcement
            try {
                winnerService.calculateAndAnnounceWinner(show);
                redirectAttributes.addFlashAttribute("success",
                        "Show completed successfully! Winner has been automatically determined and announced.");
            } catch (Exception winnerException) {
                redirectAttributes.addFlashAttribute("success",
                        "Show completed successfully! Note: Winner announcement failed - " + winnerException.getMessage());
            }

            return "redirect:/admin/shows";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/shows";
        }
    }

    @GetMapping("/contestants/{showId}")
    public String manageContestants(@PathVariable Long showId, Model model, HttpSession session) {
        // Check if user is admin
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        Show show = showService.getShowById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));
        List<Contestant> contestants = contestantService.getContestantsByShow(showId);

        model.addAttribute("show", show);
        model.addAttribute("contestants", contestants);
        return "admin/contestants/list";
    }

    @GetMapping("/contestants/create/{showId}")
    public String showCreateContestantForm(@PathVariable Long showId, Model model, HttpSession session) {
        // Check if user is admin
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        Show show = showService.getShowById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        // Get all contestants from other shows (not already in this show)
        List<Contestant> allContestants = contestantRepository.findAll();
        List<Contestant> currentShowContestants = contestantService.getContestantsByShow(showId);

        // Filter out contestants who are already in this show
        List<Contestant> availableContestants = allContestants.stream()
                .filter(contestant -> contestant.getIsActive()) // Only active contestants
                .filter(contestant -> !contestant.getShow().getId().equals(showId)) // Not in current show
                .filter(contestant -> currentShowContestants.stream()
                        .noneMatch(existing -> existing.getName().equalsIgnoreCase(contestant.getName()))) // Avoid
                // duplicate
                // names
                .toList();

        // Also get available users for creating new contestants
        List<User> allUsers = userService.getAllUsers();
        List<User> availableUsers = allUsers.stream()
                .filter(user -> user.getRole() == User.Role.USER) // Only regular users, not admins
                .filter(user -> currentShowContestants.stream()
                        .noneMatch(contestant -> contestant.getUserId() != null &&
                                contestant.getUserId().equals(user.getId())))
                .toList();

        model.addAttribute("show", show);
        model.addAttribute("contestant", new Contestant());
        model.addAttribute("availableContestants", availableContestants);
        model.addAttribute("availableUsers", availableUsers);
        return "admin/contestants/create";
    }

    @PostMapping("/contestants/create/{showId}")
    public String createContestant(@PathVariable Long showId,
                                   @ModelAttribute Contestant contestant,
                                   RedirectAttributes redirectAttributes,
                                   HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            contestantService.createContestant(
                    showId,
                    contestant.getName(),
                    contestant.getDescription(),
                    contestant.getImageUrl());

            redirectAttributes.addFlashAttribute("success", "Contestant created successfully!");
            return "redirect:/admin/contestants/" + showId;

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/contestants/create/" + showId;
        }
    }

    @PostMapping("/contestants/add-user/{showId}")
    public String addUserAsContestant(@PathVariable Long showId,
                                      @RequestParam Long userId,
                                      @RequestParam String contestantName,
                                      @RequestParam String contestantDescription,
                                      @RequestParam(required = false) String contestantBio,
                                      @RequestParam(required = false) String contestantImageUrl,
                                      RedirectAttributes redirectAttributes,
                                      HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            contestantService.createContestantWithUser(
                    showId,
                    userId,
                    contestantName,
                    contestantDescription,
                    contestantBio,
                    contestantImageUrl);

            redirectAttributes.addFlashAttribute("success", "User added as contestant successfully!");
            return "redirect:/admin/contestants/" + showId;

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/contestants/create/" + showId;
        }
    }

    @PostMapping("/contestants/add-existing/{showId}")
    public String addExistingContestant(@PathVariable Long showId,
                                        @RequestParam Long existingContestantId,
                                        RedirectAttributes redirectAttributes,
                                        HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            // Get the existing contestant
            Contestant existingContestant = contestantService.findById(existingContestantId)
                    .orElseThrow(() -> new RuntimeException("Contestant not found"));

            // Get the target show
            Show targetShow = showService.getShowById(showId)
                    .orElseThrow(() -> new RuntimeException("Show not found"));

            // Create a new contestant entry for this show based on existing contestant
            contestantService.createContestantWithUser(
                    showId,
                    existingContestant.getUserId(),
                    existingContestant.getName(),
                    existingContestant.getDescription(),
                    existingContestant.getBio(),
                    existingContestant.getImageUrl());

            redirectAttributes.addFlashAttribute("success",
                    "Contestant '" + existingContestant.getName() + "' added to " + targetShow.getTitle()
                            + " successfully!");
            return "redirect:/admin/contestants/" + showId;

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/contestants/create/" + showId;
        }
    }

    @PostMapping("/contestants/{id}/eliminate")
    public String eliminateContestant(@PathVariable Long id,
                                      RedirectAttributes redirectAttributes,
                                      HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            contestantService.eliminateContestant(id);
            redirectAttributes.addFlashAttribute("success", "Contestant eliminated successfully!");

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/dashboard";
    }

    @GetMapping("/users")
    public String manageUsers(Model model, HttpSession session) {
        // Check if user is admin
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "admin/users/list";
    }

    @GetMapping("/users/{id}")
    public String viewUser(@PathVariable Long id, Model model, HttpSession session) {
        // Check if user is admin
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);

        // Add contestant shows data if user is a contestant
        if (user.getRole() == User.Role.CONTESTANT) {
            List<Show> contestantShows = showService.getShowsByContestantUserId(id);
            model.addAttribute("contestantShows", contestantShows);
        }

        return "admin/users/view";
    }

    @GetMapping("/users/{id}/edit")
    public String editUserForm(@PathVariable Long id, Model model, HttpSession session) {
        // Check if user is admin
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        User user = userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        model.addAttribute("user", user);
        return "admin/users/edit";
    }

    @PostMapping("/users/{id}/edit")
    public String updateUser(@PathVariable Long id,
                             @RequestParam String username,
                             @RequestParam String email,
                             @RequestParam User.Role role,
                             @RequestParam Boolean isActive,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            userService.updateUser(id, username, email, role, isActive);
            redirectAttributes.addFlashAttribute("success", "User updated successfully!");
            return "redirect:/admin/users/" + id;

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/users/" + id + "/edit";
        }
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id,
                             RedirectAttributes redirectAttributes,
                             HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            // Prevent admin from deleting themselves
            Long currentUserId = (Long) session.getAttribute("userId");
            if (currentUserId != null && currentUserId.equals(id)) {
                redirectAttributes.addFlashAttribute("error", "You cannot delete your own account!");
                return "redirect:/admin/users";
            }

            userService.deleteUser(id);
            redirectAttributes.addFlashAttribute("success", "User deleted successfully!");
            return "redirect:/admin/users";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/users";
        }
    }

    @PostMapping("/users/{id}/toggle-status")
    public String toggleUserStatus(@PathVariable Long id,
                                   RedirectAttributes redirectAttributes,
                                   HttpSession session) {
        try {
            // Check if user is admin
            User.Role userRole = (User.Role) session.getAttribute("userRole");
            if (userRole != User.Role.ADMIN) {
                return "redirect:/shows";
            }

            // Prevent admin from deactivating themselves
            Long currentUserId = (Long) session.getAttribute("userId");
            if (currentUserId != null && currentUserId.equals(id)) {
                redirectAttributes.addFlashAttribute("error", "You cannot deactivate your own account!");
                return "redirect:/admin/users";
            }

            userService.toggleUserStatus(id);
            redirectAttributes.addFlashAttribute("success", "User status updated successfully!");
            return "redirect:/admin/users";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/users";
        }
    }

}
