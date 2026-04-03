package com.votingSys.service;

import com.votingSys.model.User;
import com.votingSys.model.Show;
import com.votingSys.model.Contestant;
import com.votingSys.repository.UserRepository;
import com.votingSys.repository.ShowRepository;
import com.votingSys.repository.ContestantRepository;
import com.votingSys.repository.VotingHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private ContestantRepository contestantRepository;

    @Autowired
    private VotingHistoryRepository votingHistoryRepository;

    /**
     * Get comprehensive dashboard statistics
     */
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();

        // Basic counts
        stats.put("totalUsers", userRepository.count());
        stats.put("totalShows", showRepository.count());
        stats.put("activeShows", showRepository.countByStatus(Show.Status.ACTIVE));
        stats.put("totalContestants", contestantRepository.count());
        stats.put("totalVotes", votingHistoryRepository.count());

        // Recent activity (last 7 days)
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        stats.put("recentVotes", votingHistoryRepository.countRecentVotesByUser(null, weekAgo));
        stats.put("newUsersThisWeek", userRepository.countByCreatedAtAfter(weekAgo));

        // Today's activity
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        stats.put("votesToday", votingHistoryRepository.countRecentVotesByUser(null, todayStart));

        return stats;
    }

    /**
     * Get voting trends over the last 30 days
     */
    public Map<String, Object> getVotingTrends() {
        Map<String, Object> trends = new HashMap<>();
        List<String> dates = new ArrayList<>();
        List<Long> voteCounts = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd");

        for (int i = 29; i >= 0; i--) {
            LocalDateTime date = now.minusDays(i);
            LocalDateTime dayStart = date.withHour(0).withMinute(0).withSecond(0);
            LocalDateTime dayEnd = date.withHour(23).withMinute(59).withSecond(59);

            dates.add(date.format(formatter));

            // Count votes for this day
            Long dayVotes = votingHistoryRepository.countByVoteTimestampBetween(dayStart, dayEnd);
            voteCounts.add(dayVotes != null ? dayVotes : 0L);
        }

        trends.put("dates", dates);
        trends.put("voteCounts", voteCounts);

        return trends;
    }

    /**
     * Get show performance analytics
     */
    public List<Map<String, Object>> getShowPerformance() {
        List<Show> shows = showRepository.findAll();
        List<Map<String, Object>> performance = new ArrayList<>();

        for (Show show : shows) {
            Map<String, Object> showStats = new HashMap<>();
            showStats.put("id", show.getId());
            showStats.put("title", show.getTitle());
            showStats.put("status", show.getStatus().toString());

            // Get contestants and their vote counts
            List<Contestant> contestants = contestantRepository.findByShowId(show.getId());
            Long totalVotes = contestants.stream()
                    .mapToLong(Contestant::getVoteCount)
                    .sum();

            showStats.put("contestantCount", contestants.size());
            showStats.put("totalVotes", totalVotes);
            showStats.put("createdAt", show.getCreatedAt());

            // Get top contestant
            Optional<Contestant> topContestant = contestants.stream()
                    .max(Comparator.comparing(Contestant::getVoteCount));

            if (topContestant.isPresent()) {
                showStats.put("topContestant", topContestant.get().getName());
                showStats.put("topContestantVotes", topContestant.get().getVoteCount());
            }

            performance.add(showStats);
        }

        return performance.stream()
                .sorted((a, b) -> ((Long) b.get("totalVotes")).compareTo((Long) a.get("totalVotes")))
                .collect(Collectors.toList());
    }

    /**
     * Get contestant vote distribution for a specific show
     */
    public Map<String, Object> getContestantVoteDistribution(Long showId) {
        Map<String, Object> distribution = new HashMap<>();

        Show show = showRepository.findById(showId).orElse(null);
        if (show == null) {
            return distribution;
        }

        List<Contestant> contestants = contestantRepository.findByShowId(showId);

        List<String> contestantNames = contestants.stream()
                .map(Contestant::getName)
                .collect(Collectors.toList());

        List<Long> voteCounts = contestants.stream()
                .map(Contestant::getVoteCount)
                .collect(Collectors.toList());

        distribution.put("showTitle", show.getTitle());
        distribution.put("contestantNames", contestantNames);
        distribution.put("voteCounts", voteCounts);
        distribution.put("totalVotes", voteCounts.stream().mapToLong(Long::longValue).sum());

        return distribution;
    }

    /**
     * Get user engagement metrics
     */
    public Map<String, Object> getUserEngagementMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        List<User> allUsers = userRepository.findAll();
        long totalUsers = allUsers.size();
        long activeUsers = allUsers.stream()
                .filter(User::getIsActive)
                .count();

        // Users who voted in the last 7 days
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        long recentlyActiveUsers = allUsers.stream()
                .filter(user -> user.getLastLogin() != null && user.getLastLogin().isAfter(weekAgo))
                .count();

        // Average votes per user
        double avgVotesPerUser = totalUsers > 0 ? (double) votingHistoryRepository.count() / totalUsers : 0;

        metrics.put("totalUsers", totalUsers);
        metrics.put("activeUsers", activeUsers);
        metrics.put("recentlyActiveUsers", recentlyActiveUsers);
        metrics.put("avgVotesPerUser", Math.round(avgVotesPerUser * 100.0) / 100.0);
        metrics.put("engagementRate",
                totalUsers > 0 ? Math.round((recentlyActiveUsers * 100.0 / totalUsers) * 100.0) / 100.0 : 0);

        return metrics;
    }

    /**
     * Get hourly voting pattern for today
     */
    public Map<String, Object> getTodayVotingPattern() {
        Map<String, Object> pattern = new HashMap<>();
        List<String> hours = new ArrayList<>();
        List<Long> hourlyVotes = new ArrayList<>();

        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);

        for (int hour = 0; hour < 24; hour++) {
            LocalDateTime hourStart = today.withHour(hour);
            LocalDateTime hourEnd = hourStart.plusHours(1).minusSeconds(1);

            hours.add(String.format("%02d:00", hour));

            Long votes = votingHistoryRepository.countByVoteTimestampBetween(hourStart, hourEnd);
            hourlyVotes.add(votes != null ? votes : 0L);
        }

        pattern.put("hours", hours);
        pattern.put("hourlyVotes", hourlyVotes);

        return pattern;
    }

    /**
     * Get top performing contestants across all shows
     */
    public List<Map<String, Object>> getTopContestants(int limit) {
        List<Contestant> allContestants = contestantRepository.findAll();

        return allContestants.stream()
                .sorted((a, b) -> Long.compare(b.getVoteCount(), a.getVoteCount()))
                .limit(limit)
                .map(contestant -> {
                    Map<String, Object> contestantData = new HashMap<>();
                    contestantData.put("name", contestant.getName());
                    contestantData.put("voteCount", contestant.getVoteCount());
                    contestantData.put("showTitle", contestant.getShow().getTitle());
                    contestantData.put("imageUrl", contestant.getImageUrl());
                    return contestantData;
                })
                .collect(Collectors.toList());
    }

    /**
     * Get real-time analytics data for AJAX updates
     */
    public Map<String, Object> getRealTimeData() {
        Map<String, Object> realTimeData = new HashMap<>();

        // Current active users (simplified - users who logged in today)
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        long activeToday = userRepository.countByLastLoginAfter(todayStart);

        // Votes in the last hour
        LocalDateTime hourAgo = LocalDateTime.now().minusHours(1);
        long votesLastHour = votingHistoryRepository.countRecentVotesByUser(null, hourAgo);

        // Total votes today
        long votesToday = votingHistoryRepository.countRecentVotesByUser(null, todayStart);

        realTimeData.put("activeUsersToday", activeToday);
        realTimeData.put("votesLastHour", votesLastHour);
        realTimeData.put("votesToday", votesToday);
        realTimeData.put("timestamp", LocalDateTime.now().toString());

        return realTimeData;
    }
}
