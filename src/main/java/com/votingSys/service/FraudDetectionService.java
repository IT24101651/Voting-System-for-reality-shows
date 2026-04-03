package com.votingSys.service;

import com.votingSys.model.FraudDetectionLog;
import com.votingSys.model.RateLimitLog;
import com.votingSys.model.User;
import com.votingSys.repository.FraudDetectionLogRepository;
import com.votingSys.repository.RateLimitLogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class FraudDetectionService {

    @Autowired
    private FraudDetectionLogRepository fraudLogRepository;

    @Autowired
    private RateLimitLogRepository rateLimitRepository;

    // Rate limiting configuration
    private static final Map<String, Integer> RATE_LIMITS = new HashMap<>();
    private static final Map<String, Integer> TIME_WINDOWS = new HashMap<>();

    static {
        // Action -> Max requests per time window
        RATE_LIMITS.put("VOTE", 10); // 10 votes per hour
        RATE_LIMITS.put("LOGIN", 5); // 5 login attempts per hour
        RATE_LIMITS.put("REGISTER", 3); // 3 registrations per hour

        // Action -> Time window in minutes
        TIME_WINDOWS.put("VOTE", 60); // 1 hour
        TIME_WINDOWS.put("LOGIN", 60); // 1 hour
        TIME_WINDOWS.put("REGISTER", 1440); // 24 hours
    }

    /**
     * Check if an action should be blocked due to rate limiting
     */
    public boolean isActionBlocked(String identifier, String identifierType, String actionType) {
        LocalDateTime now = LocalDateTime.now();

        // Find existing rate limit log
        Optional<RateLimitLog> existingLog = rateLimitRepository
                .findByIdentifierAndIdentifierTypeAndActionTypeAndWindowEndAfter(
                        identifier, identifierType, actionType, now);

        if (existingLog.isPresent()) {
            RateLimitLog log = existingLog.get();
            Integer limit = RATE_LIMITS.get(actionType);

            if (limit != null && log.getRequestCount() >= limit) {
                log.setBlocked(true);
                log.setLastRequest(now);
                rateLimitRepository.save(log);
                return true;
            }

            // Increment count
            log.setRequestCount(log.getRequestCount() + 1);
            log.setLastRequest(now);
            rateLimitRepository.save(log);
            return false;
        }

        // Create new rate limit log
        createRateLimitLog(identifier, identifierType, actionType);
        return false;
    }

    /**
     * Log a potentially fraudulent activity
     */
    public FraudDetectionLog logSuspiciousActivity(HttpServletRequest request, User user,
                                                   String actionType, Long resourceId, String reason) {
        FraudDetectionLog log = new FraudDetectionLog();
        log.setIpAddress(getClientIpAddress(request));
        log.setUserAgent(request.getHeader("User-Agent"));
        log.setUser(user);
        log.setActionType(actionType);
        log.setResourceId(resourceId);
        log.setReason(reason);

        // Calculate fraud score
        int fraudScore = calculateFraudScore(log);
        log.setFraudScore(fraudScore);
        log.setRiskLevel(determineRiskLevel(fraudScore));

        // Block if high risk
        if (log.getRiskLevel() == FraudDetectionLog.RiskLevel.HIGH ||
                log.getRiskLevel() == FraudDetectionLog.RiskLevel.CRITICAL) {
            log.setBlocked(true);
        }

        return fraudLogRepository.save(log);
    }

    /**
     * Check for suspicious voting patterns
     */
    public boolean isSuspiciousVoting(String ipAddress, Long userId, Long contestantId) {
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);
        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);

        // Check IP-based suspicious activity
        Long ipVotesLastHour = fraudLogRepository.countByIpAddressAndActionTypeAndTimestampAfter(
                ipAddress, "VOTE", oneHourAgo);

        // Check user-based suspicious activity
        Long userVotesLastDay = 0L;
        if (userId != null) {
            userVotesLastDay = fraudLogRepository.countByUserIdAndActionTypeAndTimestampAfter(
                    userId, "VOTE", oneDayAgo);
        }

        // Suspicious if too many votes from same IP or user
        return ipVotesLastHour > 5 || userVotesLastDay > 20;
    }

    /**
     * Get fraud detection statistics
     */
    public Map<String, Object> getFraudStatistics() {
        Map<String, Object> stats = new HashMap<>();
        LocalDateTime oneDayAgo = LocalDateTime.now().minusDays(1);

        // Basic counts
        stats.put("totalLogs", fraudLogRepository.count());
        stats.put("blockedToday", fraudLogRepository.countByBlockedTrueAndTimestampAfter(oneDayAgo));
        stats.put("highRiskToday", fraudLogRepository.countByRiskLevelAndTimestampAfter(
                FraudDetectionLog.RiskLevel.HIGH, oneDayAgo));
        stats.put("criticalRiskToday", fraudLogRepository.countByRiskLevelAndTimestampAfter(
                FraudDetectionLog.RiskLevel.CRITICAL, oneDayAgo));

        // Rate limiting stats
        stats.put("rateLimitedToday", rateLimitRepository.countByBlockedTrueAndLastRequestAfter(oneDayAgo));

        return stats;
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

    /**
     * Calculate fraud score based on various factors
     */
    private int calculateFraudScore(FraudDetectionLog log) {
        int score = 0;
        LocalDateTime oneHourAgo = LocalDateTime.now().minusHours(1);

        // Check recent activity from same IP
        List<FraudDetectionLog> recentIpActivity = fraudLogRepository
                .findByIpAddressAndTimestampAfter(log.getIpAddress(), oneHourAgo);

        if (recentIpActivity.size() > 10)
            score += 30;
        else if (recentIpActivity.size() > 5)
            score += 15;

        // Check user activity if user is present
        if (log.getUser() != null) {
            List<FraudDetectionLog> recentUserActivity = fraudLogRepository
                    .findByUserIdAndTimestampAfter(log.getUser().getId(), oneHourAgo);

            if (recentUserActivity.size() > 15)
                score += 25;
            else if (recentUserActivity.size() > 8)
                score += 10;
        }

        // Check for suspicious user agent patterns
        String userAgent = log.getUserAgent();
        if (userAgent == null || userAgent.length() < 20)
            score += 20;
        if (userAgent != null && (userAgent.contains("bot") || userAgent.contains("crawler")))
            score += 40;

        return Math.min(score, 100); // Cap at 100
    }

    /**
     * Determine risk level based on fraud score
     */
    private FraudDetectionLog.RiskLevel determineRiskLevel(int fraudScore) {
        if (fraudScore >= 80)
            return FraudDetectionLog.RiskLevel.CRITICAL;
        if (fraudScore >= 60)
            return FraudDetectionLog.RiskLevel.HIGH;
        if (fraudScore >= 30)
            return FraudDetectionLog.RiskLevel.MEDIUM;
        return FraudDetectionLog.RiskLevel.LOW;
    }

    /**
     * Create a new rate limit log
     */
    private void createRateLimitLog(String identifier, String identifierType, String actionType) {
        RateLimitLog log = new RateLimitLog();
        log.setIdentifier(identifier);
        log.setIdentifierType(identifierType);
        log.setActionType(actionType);
        log.setRequestCount(1);
        log.setWindowStart(LocalDateTime.now());

        Integer windowMinutes = TIME_WINDOWS.get(actionType);
        if (windowMinutes != null) {
            log.setWindowEnd(LocalDateTime.now().plusMinutes(windowMinutes));
        } else {
            log.setWindowEnd(LocalDateTime.now().plusHours(1)); // Default 1 hour
        }

        rateLimitRepository.save(log);
    }

    /**
     * Clean up expired rate limit logs
     */
    public void cleanupExpiredLogs() {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(7);
        rateLimitRepository.deleteExpiredLogs(cutoff);
    }
}
