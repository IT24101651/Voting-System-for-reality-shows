package com.votingSys.controller;

import com.votingSys.model.User;
import com.votingSys.model.Contestant;
import com.votingSys.service.UserService;
import com.votingSys.service.ContestantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/contestant")
public class ContestantProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private ContestantService contestantService;


    private static final String UPLOAD_DIR = "src/main/resources/static/images/contestants/";

    /**
     * Check if user is a contestant
     */
    private boolean isContestant(HttpSession session) {
        Object userRoleObj = session.getAttribute("userRole");
        return userRoleObj != null && userRoleObj.toString().equals("CONTESTANT");
    }

    /**
     * Get current user from session
     */
    private User getCurrentUser(HttpSession session) {
        Object userIdObj = session.getAttribute("userId");
        if (userIdObj != null) {
            Long userId = (Long) userIdObj;
            return userService.findById(userId).orElse(null);
        }
        return null;
    }

    /**
     * Contestant Dashboard
     */
    @GetMapping("/dashboard")
    public String contestantDashboard(Model model, HttpSession session) {
        if (!isContestant(session)) {
            return "redirect:/auth/login";
        }

        User user = getCurrentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }

        // Find contestant profiles for this user
        List<Contestant> myContestants = contestantService.findByUserId(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("contestants", myContestants);
        model.addAttribute("totalContestants", myContestants.size());

        // Calculate total votes across all contestant profiles
        long totalVotes = myContestants.stream()
                .mapToLong(Contestant::getVoteCount)
                .sum();
        model.addAttribute("totalVotes", totalVotes);

        return "contestant/dashboard";
    }

    /**
     * View specific contestant profile
     */
    @GetMapping("/profile/{contestantId}")
    public String viewProfile(@PathVariable Long contestantId, Model model, HttpSession session) {
        if (!isContestant(session)) {
            return "redirect:/auth/login";
        }

        User user = getCurrentUser(session);
        Optional<Contestant> contestantOpt = contestantService.findById(contestantId);

        if (contestantOpt.isEmpty()) {
            return "redirect:/contestant/dashboard";
        }

        Contestant contestant = contestantOpt.get();

        // Verify this contestant belongs to the current user
        if (!contestant.getUserId().equals(user.getId())) {
            return "redirect:/contestant/dashboard";
        }

        model.addAttribute("contestant", contestant);
        model.addAttribute("show", contestant.getShow());

        return "contestant/profile";
    }

    /**
     * Edit contestant profile form
     */
    @GetMapping("/edit/{contestantId}")
    public String editProfileForm(@PathVariable Long contestantId, Model model, HttpSession session) {
        if (!isContestant(session)) {
            return "redirect:/auth/login";
        }

        User user = getCurrentUser(session);
        Optional<Contestant> contestantOpt = contestantService.findById(contestantId);

        if (contestantOpt.isEmpty()) {
            return "redirect:/contestant/dashboard";
        }

        Contestant contestant = contestantOpt.get();

        // Verify this contestant belongs to the current user
        if (!contestant.getUserId().equals(user.getId())) {
            return "redirect:/contestant/dashboard";
        }

        model.addAttribute("contestant", contestant);
        model.addAttribute("show", contestant.getShow());

        return "contestant/edit";
    }

    /**
     * Update contestant profile
     */
    @PostMapping("/update/{contestantId}")
    public String updateProfile(
            @PathVariable Long contestantId,
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("bio") String bio,
            @RequestParam("profileImage") MultipartFile profileImage,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isContestant(session)) {
            return "redirect:/auth/login";
        }

        try {
            User user = getCurrentUser(session);
            Optional<Contestant> contestantOpt = contestantService.findById(contestantId);

            if (contestantOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Contestant not found");
                return "redirect:/contestant/dashboard";
            }

            Contestant contestant = contestantOpt.get();

            // Verify this contestant belongs to the current user
            if (!contestant.getUserId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("error", "Unauthorized access");
                return "redirect:/contestant/dashboard";
            }

            // Update basic information
            contestant.setName(name);
            contestant.setDescription(description);
            contestant.setBio(bio);

            // Handle image upload
            if (!profileImage.isEmpty()) {
                String imageUrl = saveProfileImage(profileImage, contestantId);
                if (imageUrl != null) {
                    contestant.setImageUrl(imageUrl);
                }
            }

            contestantService.save(contestant);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");

            return "redirect:/contestant/profile/" + contestantId;

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating profile: " + e.getMessage());
            return "redirect:/contestant/edit/" + contestantId;
        }
    }

    /**
     * Save uploaded profile image
     */
    private String saveProfileImage(MultipartFile file, Long contestantId) {
        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = "contestant_" + contestantId + "_" + System.currentTimeMillis() + extension;

            // Save file
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath);

            // Return relative URL for database storage
            return "/images/contestants/" + filename;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * View contestant statistics
     */
    @GetMapping("/stats/{contestantId}")
    public String viewStats(@PathVariable Long contestantId, Model model, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isContestant(session)) {
            redirectAttributes.addFlashAttribute("error", "Please login as a contestant to access this page");
            return "redirect:/auth/login";
        }

        User user = getCurrentUser(session);
        if (user == null) {
            redirectAttributes.addFlashAttribute("error", "Session expired. Please login again");
            return "redirect:/auth/login";
        }

        Optional<Contestant> contestantOpt = contestantService.findById(contestantId);

        if (contestantOpt.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Contestant not found");
            return "redirect:/contestant/dashboard";
        }

        Contestant contestant = contestantOpt.get();

        // Verify this contestant belongs to the current user
        if (!contestant.getUserId().equals(user.getId())) {
            redirectAttributes.addFlashAttribute("error", "You can only view your own statistics");
            return "redirect:/contestant/dashboard";
        }

        model.addAttribute("contestant", contestant);
        model.addAttribute("show", contestant.getShow());

        // Add voting statistics
        model.addAttribute("voteCount", contestant.getVoteCount());
        model.addAttribute("showTotalVotes", contestantService.getTotalVotesForShow(contestant.getShow().getId()));

        return "contestant/stats";
    }

    /**
     * Debug endpoint to list all contestants (for development only)
     */
    @GetMapping("/debug/list")
    @ResponseBody
    public String debugListContestants() {
        try {
            // Get all shows and their contestants
            StringBuilder sb = new StringBuilder();
            sb.append("All Contestants in System:\n\n");

            // Get contestants from Reality Stars show (ID 1)
            List<Contestant> realityStarsContestants = contestantService.getContestantsByShow(1L);
            if (!realityStarsContestants.isEmpty()) {
                sb.append("=== Reality Stars 2025 ===\n");
                for (Contestant c : realityStarsContestants) {
                    sb.append("ID: ").append(c.getId())
                            .append(", Name: ").append(c.getName())
                            .append(", UserID: ").append(c.getUserId())
                            .append(", Votes: ").append(c.getVoteCount())
                            .append(", Active: ").append(c.getIsActive())
                            .append("\n");
                }
                sb.append("\n");
            }

            // Get contestants from Survival Island show (ID 2)
            List<Contestant> survivalContestants = contestantService.getContestantsByShow(2L);
            if (!survivalContestants.isEmpty()) {
                sb.append("=== Survival Island ===\n");
                for (Contestant c : survivalContestants) {
                    sb.append("ID: ").append(c.getId())
                            .append(", Name: ").append(c.getName())
                            .append(", UserID: ").append(c.getUserId())
                            .append(", Votes: ").append(c.getVoteCount())
                            .append(", Active: ").append(c.getIsActive())
                            .append("\n");
                }
                sb.append("\n");
            }

            if (realityStarsContestants.isEmpty() && survivalContestants.isEmpty()) {
                sb.append("No contestants found in the system.\n");
                sb.append("Make sure the application has started and data initialization completed.\n");
            }

            return sb.toString();
        } catch (Exception e) {
            return "Error retrieving contestants: " + e.getMessage();
        }
    }
}
