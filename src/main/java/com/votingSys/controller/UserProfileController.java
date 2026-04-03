package com.votingSys.controller;

import com.votingSys.dto.UserProfileDto;
import com.votingSys.model.User;
import com.votingSys.model.VotingHistory;
import com.votingSys.service.UserService;
import com.votingSys.service.UserProfileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpSession;

import java.util.Map;

@Controller
@RequestMapping("/profile")
public class UserProfileController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserProfileService userProfileService;

    @GetMapping
    public String viewProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/auth/login";
        }

        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            return "redirect:/auth/login";
        }

        // Get user statistics
        Map<String, Object> stats = userProfileService.getUserStatistics(userId);

        // Get recent voting history (first 10)
        Page<VotingHistory> recentVotes = userProfileService.getUserVotingHistory(userId, 0, 10);

        model.addAttribute("user", user);
        model.addAttribute("stats", stats);
        model.addAttribute("recentVotes", recentVotes.getContent());
        model.addAttribute("profileDto", new UserProfileDto(
                user.getFirstName(),
                user.getLastName(),
                user.getBio(),
                user.getProfileImageUrl()
        ));

        return "profile/view";
    }

    @GetMapping("/edit")
    public String editProfile(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/auth/login";
        }

        User user = userService.findById(userId).orElse(null);
        if (user == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("user", user);
        model.addAttribute("profileDto", new UserProfileDto(
                user.getFirstName(),
                user.getLastName(),
                user.getBio(),
                user.getProfileImageUrl()
        ));

        return "profile/edit";
    }

    @PostMapping("/update")
    public String updateProfile(@ModelAttribute UserProfileDto profileDto,
                                @RequestParam(value = "profileImageFile", required = false) MultipartFile profileImageFile,
                                HttpSession session,
                                RedirectAttributes redirectAttributes) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return "redirect:/auth/login";
            }

            // Handle file upload if provided
            if (profileImageFile != null && !profileImageFile.isEmpty()) {
                userProfileService.updateProfileWithImage(userId, profileDto, profileImageFile);
            } else {
                userProfileService.updateProfile(userId, profileDto);
            }

            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");

            return "redirect:/profile";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/profile/edit";
        }
    }

    @GetMapping("/history")
    public String votingHistory(@RequestParam(defaultValue = "0") int page,
                                HttpSession session,
                                Model model) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return "redirect:/auth/login";
            }

            Page<VotingHistory> votingHistory = userProfileService.getUserVotingHistory(userId, page, 20);
            Map<String, Object> stats = userProfileService.getUserStatistics(userId);

            model.addAttribute("votingHistory", votingHistory);
            model.addAttribute("stats", stats);
            model.addAttribute("currentPage", page);

            return "profile/history";
        } catch (Exception e) {
            e.printStackTrace();
            model.addAttribute("error", "Error loading voting history: " + e.getMessage());
            model.addAttribute("votingHistory", org.springframework.data.domain.Page.empty());
            model.addAttribute("stats", new java.util.HashMap<>());
            model.addAttribute("currentPage", 0);
            return "profile/history";
        }
    }

    @GetMapping("/statistics")
    public String userStatistics(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/auth/login";
        }

        Map<String, Object> stats = userProfileService.getUserStatistics(userId);
        User user = userService.findById(userId).orElse(null);

        model.addAttribute("stats", stats);
        model.addAttribute("user", user);

        return "profile/statistics";
    }
}
