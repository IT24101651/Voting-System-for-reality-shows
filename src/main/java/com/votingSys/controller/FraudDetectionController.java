package com.votingSys.controller;

import com.votingSys.model.FraudDetectionLog;
import com.votingSys.model.User;
import com.votingSys.service.FraudDetectionService;
import com.votingSys.repository.FraudDetectionLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Map;

@Controller
@RequestMapping("/admin/fraud")
public class FraudDetectionController {

    @Autowired
    private FraudDetectionService fraudDetectionService;

    @Autowired
    private FraudDetectionLogRepository fraudLogRepository;

    @GetMapping("/dashboard")
    public String fraudDashboard(Model model, HttpSession session) {
        // Check if user is admin
        Object userRoleObj = session.getAttribute("userRole");
        if (userRoleObj == null || !userRoleObj.toString().equals("ADMIN")) {
            return "redirect:/auth/login";
        }

        // Get fraud statistics
        Map<String, Object> stats = fraudDetectionService.getFraudStatistics();
        model.addAttribute("stats", stats);

        // Get recent high-risk activities
        Pageable pageable = PageRequest.of(0, 10);
        Page<FraudDetectionLog> highRiskLogs = fraudLogRepository
                .findByRiskLevelOrderByTimestampDesc(FraudDetectionLog.RiskLevel.HIGH, pageable);
        model.addAttribute("highRiskLogs", highRiskLogs);

        // Get recent blocked activities
        Page<FraudDetectionLog> blockedLogs = fraudLogRepository
                .findByBlockedTrueOrderByTimestampDesc(pageable);
        model.addAttribute("blockedLogs", blockedLogs);

        return "admin/fraud/dashboard";
    }

    @GetMapping("/logs")
    public String fraudLogs(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "ALL") String riskLevel,
                            Model model, HttpSession session) {
        // Check if user is admin
        Object userRoleObj = session.getAttribute("userRole");
        if (userRoleObj == null || !userRoleObj.toString().equals("ADMIN")) {
            return "redirect:/auth/login";
        }

        Pageable pageable = PageRequest.of(page, 20);
        Page<FraudDetectionLog> logs;

        if ("ALL".equals(riskLevel)) {
            logs = fraudLogRepository.findAll(pageable);
        } else {
            FraudDetectionLog.RiskLevel level = FraudDetectionLog.RiskLevel.valueOf(riskLevel);
            logs = fraudLogRepository.findByRiskLevelOrderByTimestampDesc(level, pageable);
        }

        model.addAttribute("logs", logs);
        model.addAttribute("currentPage", page);
        model.addAttribute("selectedRiskLevel", riskLevel);

        return "admin/fraud/logs";
    }

    @GetMapping("/api/stats")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getFraudStats(HttpSession session) {
        // Check if user is admin
        Object userRoleObj = session.getAttribute("userRole");
        if (userRoleObj == null || !userRoleObj.toString().equals("ADMIN")) {
            return ResponseEntity.status(403).build();
        }

        Map<String, Object> stats = fraudDetectionService.getFraudStatistics();
        return ResponseEntity.ok(stats);
    }

    @PostMapping("/cleanup")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> cleanupLogs(HttpSession session) {
        // Check if user is admin
        Object userRoleObj = session.getAttribute("userRole");
        if (userRoleObj == null || !userRoleObj.toString().equals("ADMIN")) {
            return ResponseEntity.status(403).build();
        }

        try {
            fraudDetectionService.cleanupExpiredLogs();
            return ResponseEntity.ok(Map.of("success", true, "message", "Expired logs cleaned up successfully"));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Error cleaning up logs: " + e.getMessage()));
        }
    }

    @GetMapping("/test")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> testFraudDetection(HttpSession session, HttpServletRequest request) {
        // Check if user is admin
        Object userRoleObj = session.getAttribute("userRole");
        if (userRoleObj == null || !userRoleObj.toString().equals("ADMIN")) {
            return ResponseEntity.status(403).build();
        }

        try {
            // Create a test log entry
            Long userId = (Long) session.getAttribute("userId");
            if (userId != null) {
                User user = new User();
                user.setId(userId);
                user.setUsername("test-admin");

                FraudDetectionLog testLog = fraudDetectionService.logSuspiciousActivity(
                        request, user, "TEST", 999L, "Test fraud detection system");

                return ResponseEntity.ok(Map.of(
                        "success", true,
                        "message", "Test log created successfully",
                        "logId", testLog.getId(),
                        "fraudScore", testLog.getFraudScore(),
                        "riskLevel", testLog.getRiskLevel().toString()
                ));
            } else {
                return ResponseEntity.badRequest()
                        .body(Map.of("success", false, "message", "No user session found"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("success", false, "message", "Error creating test log: " + e.getMessage()));
        }
    }
}
