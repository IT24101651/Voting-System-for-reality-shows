package com.votingSys.service;

import com.votingSys.dto.UserProfileDto;
import com.votingSys.model.User;
import com.votingSys.model.VotingHistory;
import com.votingSys.repository.UserRepository;
import com.votingSys.repository.VotingHistoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
@Transactional
public class UserProfileService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private VotingHistoryRepository votingHistoryRepository;

    @Autowired
    private FileStorageService fileStorageService;

    public User updateProfile(Long userId, UserProfileDto profileDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFirstName(profileDto.getFirstName());
        user.setLastName(profileDto.getLastName());
        user.setBio(profileDto.getBio());
        user.setProfileImageUrl(profileDto.getProfileImageUrl());

        return userRepository.save(user);
    }

    public User updateProfileWithImage(Long userId, UserProfileDto profileDto, MultipartFile imageFile) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Update basic profile information
        user.setFirstName(profileDto.getFirstName());
        user.setLastName(profileDto.getLastName());
        user.setBio(profileDto.getBio());

        // Handle image upload if provided
        if (imageFile != null && !imageFile.isEmpty()) {
            try {
                // Store file and get the path
                String imagePath = fileStorageService.storeFile(imageFile);

                // Delete old image if exists
                if (user.getProfileImageUrl() != null && user.getProfileImageUrl().startsWith("/uploads/")) {
                    fileStorageService.deleteFile(user.getProfileImageUrl());
                }

                // Update with new image path
                user.setProfileImageUrl(imagePath);

            } catch (IOException e) {
                throw new RuntimeException("Failed to upload image: " + e.getMessage());
            }
        }

        return userRepository.save(user);
    }

    public UserProfileDto getUserProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return new UserProfileDto(
                user.getFirstName(),
                user.getLastName(),
                user.getBio(),
                user.getProfileImageUrl()
        );
    }

    public Page<VotingHistory> getUserVotingHistory(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return votingHistoryRepository.findByUserIdOrderByVoteTimestampDesc(userId, pageable);
    }

    public List<VotingHistory> getUserVotingHistory(Long userId) {
        return votingHistoryRepository.findByUserIdOrderByVoteTimestampDesc(userId);
    }

    public Map<String, Object> getUserStatistics(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        // Basic stats
        Long totalVotes = votingHistoryRepository.countByUserId(userId);
        stats.put("totalVotes", totalVotes);

        // Recent activity (last 7 days)
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);
        Long recentVotes = votingHistoryRepository.countRecentVotesByUser(userId, weekAgo);
        stats.put("recentVotes", recentVotes);

        // Most voted shows
        List<Object[]> mostVotedShows = votingHistoryRepository.findMostVotedShowsByUser(userId);
        stats.put("mostVotedShows", mostVotedShows);

        // User info
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            stats.put("memberSince", user.getCreatedAt());
            stats.put("lastLogin", user.getLastLogin());
        }

        return stats;
    }

    public void updateLastLogin(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
        }
    }

    public void incrementUserVoteCount(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            user.setTotalVotes(user.getTotalVotes() + 1);
            userRepository.save(user);
        }
    }

    public List<VotingHistory> getUserVotingHistoryForShow(Long userId, Long showId) {
        return votingHistoryRepository.findByUserIdAndShowId(userId, showId);
    }
}
