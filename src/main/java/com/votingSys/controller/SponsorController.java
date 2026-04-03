package com.votingSys.controller;

import com.votingSys.model.Advertisement;
import com.votingSys.model.User;
import com.votingSys.service.AdService;
import com.votingSys.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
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
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/sponsor")
public class SponsorController {

    @Autowired
    private AdService adService;

    @Autowired
    private UserService userService;

    private static final String UPLOAD_DIR = "src/main/resources/static/images/ads/";

    /**
     * Check if user is a sponsor
     */
    private boolean isSponsor(HttpSession session) {
        Object userRoleObj = session.getAttribute("userRole");
        return userRoleObj != null && userRoleObj.toString().equals("SPONSOR");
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
     * Sponsor Dashboard
     */
    @GetMapping("/dashboard")
    public String sponsorDashboard(Model model, HttpSession session) {
        if (!isSponsor(session)) {
            return "redirect:/auth/login";
        }

        User user = getCurrentUser(session);
        if (user == null) {
            return "redirect:/auth/login";
        }

        // Get sponsor's advertisements
        List<Advertisement> ads = adService.getAdvertisementsBySponsor(user.getId());
        List<Advertisement> activeAds = adService.getActiveAdvertisementsBySponsor(user.getId());

        // Get sponsor statistics
        AdService.SponsorStats stats = adService.getSponsorStats(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("advertisements", ads);
        model.addAttribute("activeAds", activeAds);
        model.addAttribute("stats", stats);
        model.addAttribute("totalAds", ads.size());

        return "sponsor/dashboard";
    }

    /**
     * Create new advertisement form
     */
    @GetMapping("/ads/create")
    public String createAdForm(Model model, HttpSession session) {
        if (!isSponsor(session)) {
            return "redirect:/auth/login";
        }

        model.addAttribute("placementTypes", Advertisement.PlacementType.values());
        model.addAttribute("targetAudiences", Advertisement.TargetAudience.values());

        return "sponsor/create-ad";
    }

    /**
     * Create new advertisement
     */
    @PostMapping("/ads/create")
    public String createAd(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("clickUrl") String clickUrl,
            @RequestParam("placementType") Advertisement.PlacementType placementType,
            @RequestParam("targetAudience") Advertisement.TargetAudience targetAudience,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(value = "budget", required = false) Double budget,
            @RequestParam(value = "costPerClick", required = false) Double costPerClick,
            @RequestParam(value = "priority", required = false) Integer priority,
            @RequestParam("adImage") MultipartFile adImage,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isSponsor(session)) {
            return "redirect:/auth/login";
        }

        try {
            User user = getCurrentUser(session);
            if (user == null) {
                redirectAttributes.addFlashAttribute("error", "User session expired");
                return "redirect:/auth/login";
            }

            // Handle image upload
            String imageUrl = null;
            if (!adImage.isEmpty()) {
                imageUrl = saveAdImage(adImage);
                if (imageUrl == null) {
                    redirectAttributes.addFlashAttribute("error", "Failed to upload image");
                    return "redirect:/sponsor/ads/create";
                }
            }

            // Create advertisement
            Advertisement ad = adService.createAdvertisement(
                    user.getId(), title, description, imageUrl, clickUrl,
                    placementType, targetAudience, startDate, endDate,
                    budget, costPerClick, priority
            );

            redirectAttributes.addFlashAttribute("success", "Advertisement created successfully!");
            return "redirect:/sponsor/ads/" + ad.getId();

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating advertisement: " + e.getMessage());
            return "redirect:/sponsor/ads/create";
        }
    }

    /**
     * View advertisement details
     */
    @GetMapping("/ads/{id}")
    public String viewAd(@PathVariable Long id, Model model, HttpSession session) {
        if (!isSponsor(session)) {
            return "redirect:/auth/login";
        }

        User user = getCurrentUser(session);
        Optional<Advertisement> adOpt = adService.getAdvertisementById(id);

        if (adOpt.isEmpty()) {
            return "redirect:/sponsor/dashboard";
        }

        Advertisement ad = adOpt.get();

        // Verify this ad belongs to the current sponsor
        if (!ad.getSponsorId().equals(user.getId())) {
            return "redirect:/sponsor/dashboard";
        }

        model.addAttribute("advertisement", ad);

        return "sponsor/ad-details";
    }

    /**
     * Edit advertisement form
     */
    @GetMapping("/ads/{id}/edit")
    public String editAdForm(@PathVariable Long id, Model model, HttpSession session) {
        if (!isSponsor(session)) {
            return "redirect:/auth/login";
        }

        User user = getCurrentUser(session);
        Optional<Advertisement> adOpt = adService.getAdvertisementById(id);

        if (adOpt.isEmpty()) {
            return "redirect:/sponsor/dashboard";
        }

        Advertisement ad = adOpt.get();

        // Verify this ad belongs to the current sponsor
        if (!ad.getSponsorId().equals(user.getId())) {
            return "redirect:/sponsor/dashboard";
        }

        model.addAttribute("advertisement", ad);
        model.addAttribute("placementTypes", Advertisement.PlacementType.values());
        model.addAttribute("targetAudiences", Advertisement.TargetAudience.values());

        return "sponsor/edit-ad";
    }

    /**
     * Update advertisement
     */
    @PostMapping("/ads/{id}/update")
    public String updateAd(
            @PathVariable Long id,
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("clickUrl") String clickUrl,
            @RequestParam("placementType") Advertisement.PlacementType placementType,
            @RequestParam("targetAudience") Advertisement.TargetAudience targetAudience,
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(value = "budget", required = false) Double budget,
            @RequestParam(value = "costPerClick", required = false) Double costPerClick,
            @RequestParam(value = "priority", required = false) Integer priority,
            @RequestParam("adImage") MultipartFile adImage,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        if (!isSponsor(session)) {
            return "redirect:/auth/login";
        }

        try {
            User user = getCurrentUser(session);
            Optional<Advertisement> adOpt = adService.getAdvertisementById(id);

            if (adOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Advertisement not found");
                return "redirect:/sponsor/dashboard";
            }

            Advertisement ad = adOpt.get();

            // Verify this ad belongs to the current sponsor
            if (!ad.getSponsorId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("error", "Unauthorized access");
                return "redirect:/sponsor/dashboard";
            }

            // Handle image upload
            String imageUrl = ad.getImageUrl(); // Keep existing image if no new one uploaded
            if (!adImage.isEmpty()) {
                String newImageUrl = saveAdImage(adImage);
                if (newImageUrl != null) {
                    imageUrl = newImageUrl;
                }
            }

            // Update advertisement
            adService.updateAdvertisement(id, title, description, imageUrl, clickUrl,
                    placementType, targetAudience, startDate, endDate,
                    budget, costPerClick, priority);

            redirectAttributes.addFlashAttribute("success", "Advertisement updated successfully!");
            return "redirect:/sponsor/ads/" + id;

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating advertisement: " + e.getMessage());
            return "redirect:/sponsor/ads/" + id + "/edit";
        }
    }

    /**
     * Toggle advertisement status
     */
    @PostMapping("/ads/{id}/toggle")
    public String toggleAdStatus(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isSponsor(session)) {
            return "redirect:/auth/login";
        }

        try {
            User user = getCurrentUser(session);
            Optional<Advertisement> adOpt = adService.getAdvertisementById(id);

            if (adOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Advertisement not found");
                return "redirect:/sponsor/dashboard";
            }

            Advertisement ad = adOpt.get();

            // Verify this ad belongs to the current sponsor
            if (!ad.getSponsorId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("error", "Unauthorized access");
                return "redirect:/sponsor/dashboard";
            }

            Advertisement updatedAd = adService.toggleAdvertisementStatus(id);
            String status = updatedAd.getIsActive() ? "activated" : "deactivated";
            redirectAttributes.addFlashAttribute("success", "Advertisement " + status + " successfully!");

            return "redirect:/sponsor/ads/" + id;

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating advertisement status: " + e.getMessage());
            return "redirect:/sponsor/dashboard";
        }
    }

    /**
     * Delete advertisement
     */
    @PostMapping("/ads/{id}/delete")
    public String deleteAd(@PathVariable Long id, HttpSession session, RedirectAttributes redirectAttributes) {
        if (!isSponsor(session)) {
            return "redirect:/auth/login";
        }

        try {
            User user = getCurrentUser(session);
            Optional<Advertisement> adOpt = adService.getAdvertisementById(id);

            if (adOpt.isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Advertisement not found");
                return "redirect:/sponsor/dashboard";
            }

            Advertisement ad = adOpt.get();

            // Verify this ad belongs to the current sponsor
            if (!ad.getSponsorId().equals(user.getId())) {
                redirectAttributes.addFlashAttribute("error", "Unauthorized access");
                return "redirect:/sponsor/dashboard";
            }

            adService.deleteAdvertisement(id);
            redirectAttributes.addFlashAttribute("success", "Advertisement deleted successfully!");

            return "redirect:/sponsor/dashboard";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting advertisement: " + e.getMessage());
            return "redirect:/sponsor/dashboard";
        }
    }

    /**
     * Save uploaded ad image
     */
    private String saveAdImage(MultipartFile file) {
        try {
            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Generate unique filename
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String filename = "ad_" + System.currentTimeMillis() + extension;

            // Save file
            Path filePath = uploadPath.resolve(filename);
            Files.copy(file.getInputStream(), filePath);

            // Return relative URL for database storage
            return "/images/ads/" + filename;

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * API endpoint to record ad impression
     */
    @PostMapping("/api/ads/{id}/impression")
    @ResponseBody
    public String recordImpression(@PathVariable Long id) {
        try {
            adService.recordImpression(id);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }

    /**
     * API endpoint to record ad click
     */
    @PostMapping("/api/ads/{id}/click")
    @ResponseBody
    public String recordClick(@PathVariable Long id) {
        try {
            adService.recordClick(id);
            return "success";
        } catch (Exception e) {
            return "error";
        }
    }
}
