package com.votingSys.service;

import com.votingSys.model.User;
import com.votingSys.model.Contestant;
import com.votingSys.model.Vote;
import com.votingSys.model.VotingHistory;
import com.votingSys.repository.VoteRepository;
import com.votingSys.repository.UserRepository;
import com.votingSys.repository.ContestantRepository;
import com.votingSys.repository.VotingHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;

import java.util.Optional;

@Service
@Transactional
public class VotingService {

    @Autowired
    private VoteRepository voteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ContestantRepository contestantRepository;

    @Autowired
    private ContestantService contestantService;

    @Autowired
    private VotingHistoryRepository votingHistoryRepository;

    @Autowired
    private UserProfileService userProfileService;

    @Autowired
    private FraudDetectionService fraudDetectionService;

    public Vote castVote(Long userId, Long contestantId) {
        return castVote(userId, contestantId, null);
    }

    public Vote castVote(Long userId, Long contestantId, HttpServletRequest request) {
        // Validate user exists and is active
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getIsActive()) {
            throw new RuntimeException("User account is not active");
        }

        // Validate contestant exists and is active
        Contestant contestant = contestantRepository.findById(contestantId)
                .orElseThrow(() -> new RuntimeException("Contestant not found"));

        if (!contestant.getIsActive()) {
            throw new RuntimeException("Contestant is not active");
        }

        // Fraud detection checks (with error handling)
        if (request != null) {
            try {
                String ipAddress = getClientIpAddress(request);

                // Log all voting attempts for monitoring
                fraudDetectionService.logSuspiciousActivity(request, user, "VOTE", contestantId,
                        "Regular voting attempt");

                // Check rate limiting
                if (fraudDetectionService.isActionBlocked(ipAddress, "IP", "VOTE")) {
                    fraudDetectionService.logSuspiciousActivity(request, user, "VOTE", contestantId,
                            "Rate limit exceeded - IP blocked");
                    throw new RuntimeException("Too many votes from this IP address. Please try again later.");
                }

                if (fraudDetectionService.isActionBlocked(userId.toString(), "USER_ID", "VOTE")) {
                    fraudDetectionService.logSuspiciousActivity(request, user, "VOTE", contestantId,
                            "Rate limit exceeded - User blocked");
                    throw new RuntimeException("You are voting too frequently. Please slow down.");
                }

                // Check for suspicious voting patterns
                if (fraudDetectionService.isSuspiciousVoting(ipAddress, userId, contestantId)) {
                    fraudDetectionService.logSuspiciousActivity(request, user, "VOTE", contestantId,
                            "Suspicious voting pattern detected");
                    throw new RuntimeException("Suspicious voting activity detected. Your vote has been blocked.");
                }
            } catch (Exception e) {
                // Log fraud detection error but don't block voting
                System.err.println("Fraud detection error (voting will continue): " + e.getMessage());
                e.printStackTrace();
                // Continue with voting process
            }
        }

        // Check if user has already voted for this contestant
        if (voteRepository.existsByUserIdAndContestantId(userId, contestantId)) {
            throw new RuntimeException("You have already voted for this contestant");
        }

        // Create and save the vote
        Vote vote = new Vote();
        vote.setUser(user);
        vote.setContestant(contestant);

        Vote savedVote = voteRepository.save(vote);

        // Update contestant vote count
        contestantService.incrementVoteCount(contestantId);

        // Track voting history
        VotingHistory history = new VotingHistory();
        history.setUser(user);
        history.setContestant(contestant);
        history.setShow(contestant.getShow());
        history.setVoteType("REGULAR");
        votingHistoryRepository.save(history);

        // Update user vote count
        userProfileService.incrementUserVoteCount(userId);

        // Log successful vote (with error handling)
        if (request != null) {
            try {
                fraudDetectionService.logSuspiciousActivity(request, user, "VOTE", contestantId,
                        "Vote cast successfully");
            } catch (Exception e) {
                // Log fraud detection error but don't affect voting
                System.err.println("Fraud detection logging error: " + e.getMessage());
            }
        }

        return savedVote;
    }

    public boolean hasUserVotedForContestant(Long userId, Long contestantId) {
        return voteRepository.existsByUserIdAndContestantId(userId, contestantId);
    }

    public Optional<Vote> getUserVoteForContestant(Long userId, Long contestantId) {
        return voteRepository.findByUserIdAndContestantId(userId, contestantId);
    }

    public Long getVoteCountForContestant(Long contestantId) {
        return voteRepository.countVotesByContestantId(contestantId);
    }

    public Long getTotalVotesByUser(Long userId) {
        return voteRepository.countVotesByUserId(userId);
    }

    public boolean removeVote(Long userId, Long contestantId) {
        Optional<Vote> voteOpt = voteRepository.findByUserIdAndContestantId(userId, contestantId);

        if (voteOpt.isPresent()) {
            Vote vote = voteOpt.get();
            voteRepository.delete(vote);

            // Decrement contestant vote count
            Contestant contestant = vote.getContestant();
            if (contestant.getVoteCount() > 0) {
                contestant.setVoteCount(contestant.getVoteCount() - 1);
                contestantRepository.save(contestant);
            }

        }

        return false;
    }

    /**
     * Get client IP address from request
     */
    private String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddr();
    }

    public void validateVotingEligibility(Long userId, Long contestantId) {
        // Check if user exists and is active
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getIsActive()) {
            throw new RuntimeException("User account is not active");
        }

        // Check if contestant exists and is active
        Contestant contestant = contestantRepository.findById(contestantId)
                .orElseThrow(() -> new RuntimeException("Contestant not found"));

        if (!contestant.getIsActive()) {
            throw new RuntimeException("Contestant is not active");
        }

        // Check if user has already voted
        if (hasUserVotedForContestant(userId, contestantId)) {
            throw new RuntimeException("You have already voted for this contestant");
        }
    }
}
