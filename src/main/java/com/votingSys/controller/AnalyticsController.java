package com.votingSys.controller;

import com.votingSys.service.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;

import java.util.Map;

@Controller
@RequestMapping("/analytics")
public class AnalyticsController {

    @Autowired
    private AnalyticsService analyticsService;

    /**
     * Admin Analytics Dashboard
     */
    @GetMapping("/dashboard")
    public String adminDashboard(HttpSession session, Model model) {
        // Check if user is admin
        if (session.getAttribute("userRole") == null ||
                !session.getAttribute("userRole").toString().equals("ADMIN")) {
            return "redirect:/auth/login";
        }

        // Get dashboard statistics
        Map<String, Object> dashboardStats = analyticsService.getDashboardStats();
        Map<String, Object> votingTrends = analyticsService.getVotingTrends();
        Map<String, Object> userEngagement = analyticsService.getUserEngagementMetrics();

        model.addAttribute("dashboardStats", dashboardStats);
        model.addAttribute("votingTrends", votingTrends);
        model.addAttribute("userEngagement", userEngagement);
        model.addAttribute("showPerformance", analyticsService.getShowPerformance());
        model.addAttribute("topContestants", analyticsService.getTopContestants(10));

        return "analytics/dashboard";
    }

    /**
     * Show-specific analytics
     */
    @GetMapping("/show/{showId}")
    public String showAnalytics(@PathVariable Long showId, HttpSession session, Model model) {
        // Check if user is admin
        if (session.getAttribute("userRole") == null ||
                !session.getAttribute("userRole").toString().equals("ADMIN")) {
            return "redirect:/auth/login";
        }

        Map<String, Object> contestantDistribution = analyticsService.getContestantVoteDistribution(showId);
        model.addAttribute("contestantDistribution", contestantDistribution);
        model.addAttribute("showId", showId);

        return "analytics/show-details";
    }

    /**
     * API endpoint for real-time data updates
     */
    @GetMapping("/api/realtime")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRealTimeData(HttpSession session) {
        // Check if user is admin
        if (session.getAttribute("userRole") == null ||
                !session.getAttribute("userRole").toString().equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> realTimeData = analyticsService.getRealTimeData();
        return ResponseEntity.ok(realTimeData);
    }

    /**
     * API endpoint for voting trends data
     */
    @GetMapping("/api/voting-trends")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getVotingTrends(HttpSession session) {
        // Check if user is admin
        if (session.getAttribute("userRole") == null ||
                !session.getAttribute("userRole").toString().equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> votingTrends = analyticsService.getVotingTrends();
        return ResponseEntity.ok(votingTrends);
    }

    /**
     * API endpoint for today's voting pattern
     */
    @GetMapping("/api/today-pattern")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTodayVotingPattern(HttpSession session) {
        // Check if user is admin
        if (session.getAttribute("userRole") == null ||
                !session.getAttribute("userRole").toString().equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> todayPattern = analyticsService.getTodayVotingPattern();
        return ResponseEntity.ok(todayPattern);
    }

    /**
     * API endpoint for contestant vote distribution
     */
    @GetMapping("/api/show/{showId}/distribution")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getContestantDistribution(@PathVariable Long showId, HttpSession session) {
        // Check if user is admin
        if (session.getAttribute("userRole") == null ||
                !session.getAttribute("userRole").toString().equals("ADMIN")) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Map<String, Object> distribution = analyticsService.getContestantVoteDistribution(showId);
        return ResponseEntity.ok(distribution);
    }

    /**
     * User Analytics - Personal statistics for logged-in users
     */
    @GetMapping("/personal")
    public String personalAnalytics(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/auth/login";
        }

        // Get basic dashboard stats for context
        Map<String, Object> dashboardStats = analyticsService.getDashboardStats();
        model.addAttribute("dashboardStats", dashboardStats);

        return "analytics/personal";
    }
}
