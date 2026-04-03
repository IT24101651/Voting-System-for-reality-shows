package com.votingSys.controller;

import com.votingSys.dto.VoteRequest;
import com.votingSys.model.Vote;
import com.votingSys.service.VotingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/vote")
public class VotingController {

    @Autowired
    private VotingService votingService;

    @PostMapping("/cast")
    public String castVote(@ModelAttribute VoteRequest voteRequest,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                redirectAttributes.addFlashAttribute("error", "Please login to vote");
                return "redirect:/auth/login";
            }

            votingService.castVote(userId, voteRequest.getContestantId());
            redirectAttributes.addFlashAttribute("success", "Your vote has been cast successfully!");

            return "redirect:/shows/" + getShowIdFromContestant(voteRequest.getContestantId());

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/shows";
        }
    }

    @PostMapping("/api/cast")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> castVoteApi(@RequestBody VoteRequest voteRequest,
                                                           HttpSession session,
                                                           HttpServletRequest request) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("success", false);
                response.put("message", "Please login to vote");
                return ResponseEntity.status(401).body(response);
            }

            Vote vote = votingService.castVote(userId, voteRequest.getContestantId(), request);

            response.put("success", true);
            response.put("message", "Vote cast successfully!");
            response.put("voteId", vote.getId());

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            // Log the actual error for debugging
            System.err.println("Voting API error: " + e.getMessage());
            e.printStackTrace();

            response.put("success", false);
            response.put("message", e.getMessage());
            response.put("error", "Debug: " + e.getClass().getSimpleName());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/api/check/{contestantId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkVoteStatus(@PathVariable Long contestantId,
                                                               HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("hasVoted", false);
                response.put("message", "User not logged in");
                return ResponseEntity.ok(response);
            }

            boolean hasVoted = votingService.hasUserVotedForContestant(userId, contestantId);
            Long voteCount = votingService.getVoteCountForContestant(contestantId);

            response.put("hasVoted", hasVoted);
            response.put("voteCount", voteCount);

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @DeleteMapping("/api/remove/{contestantId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> removeVote(@PathVariable Long contestantId,
                                                          HttpSession session) {
        Map<String, Object> response = new HashMap<>();

        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                response.put("success", false);
                response.put("message", "Please login first");
                return ResponseEntity.status(401).body(response);
            }

            boolean removed = votingService.removeVote(userId, contestantId);

            if (removed) {
                response.put("success", true);
                response.put("message", "Vote removed successfully!");
            } else {
                response.put("success", false);
                response.put("message", "No vote found to remove");
            }

            return ResponseEntity.ok(response);

        } catch (RuntimeException e) {
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    // Helper method to get show ID from contestant (you might want to implement
    // this properly)
    private Long getShowIdFromContestant(Long contestantId) {
        // This is a simplified implementation
        // In a real scenario, you'd fetch the contestant and get the show ID
        return 1L; // Default to show 1 for now
    }
}
