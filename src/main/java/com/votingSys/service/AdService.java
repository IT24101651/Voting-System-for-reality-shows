package com.votingSys.service;

import com.votingSys.model.Advertisement;
import com.votingSys.model.User;
import com.votingSys.repository.AdvertisementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Arrays;

@Service
@Transactional
public class AdService {

    @Autowired
    private AdvertisementRepository advertisementRepository;

    /**
     * Create a new advertisement
     */
    public Advertisement createAdvertisement(Long sponsorId, String title, String description,
                                             String imageUrl, String clickUrl,
                                             Advertisement.PlacementType placementType,
                                             Advertisement.TargetAudience targetAudience,
                                             LocalDateTime startDate, LocalDateTime endDate,
                                             Double budget, Double costPerClick, Integer priority) {
        Advertisement ad = new Advertisement();
        ad.setSponsorId(sponsorId);
        ad.setTitle(title);
        ad.setDescription(description);
        ad.setImageUrl(imageUrl);
        ad.setClickUrl(clickUrl);
        ad.setPlacementType(placementType);
        ad.setTargetAudience(targetAudience);
        ad.setStartDate(startDate);
        ad.setEndDate(endDate);
        ad.setBudget(budget);
        ad.setCostPerClick(costPerClick);
        ad.setPriority(priority != null ? priority : 1);
        ad.setIsActive(true);

        return advertisementRepository.save(ad);
    }

    /**
     * Get all advertisements for a sponsor
     */
    public List<Advertisement> getAdvertisementsBySponsor(Long sponsorId) {
        return advertisementRepository.findBySponsorId(sponsorId);
    }

    /**
     * Get active advertisements for a sponsor
     */
    public List<Advertisement> getActiveAdvertisementsBySponsor(Long sponsorId) {
        return advertisementRepository.findBySponsorIdAndIsActive(sponsorId, true);
    }

    /**
     * Get advertisement by ID
     */
    public Optional<Advertisement> getAdvertisementById(Long id) {
        return advertisementRepository.findById(id);
    }

    /**
     * Update advertisement
     */
    public Advertisement updateAdvertisement(Long id, String title, String description,
                                             String imageUrl, String clickUrl,
                                             Advertisement.PlacementType placementType,
                                             Advertisement.TargetAudience targetAudience,
                                             LocalDateTime startDate, LocalDateTime endDate,
                                             Double budget, Double costPerClick, Integer priority) {
        Advertisement ad = advertisementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Advertisement not found"));

        ad.setTitle(title);
        ad.setDescription(description);
        ad.setImageUrl(imageUrl);
        ad.setClickUrl(clickUrl);
        ad.setPlacementType(placementType);
        ad.setTargetAudience(targetAudience);
        ad.setStartDate(startDate);
        ad.setEndDate(endDate);
        ad.setBudget(budget);
        ad.setCostPerClick(costPerClick);
        ad.setPriority(priority != null ? priority : 1);

        return advertisementRepository.save(ad);
    }

    /**
     * Toggle advertisement active status
     */
    public Advertisement toggleAdvertisementStatus(Long id) {
        Advertisement ad = advertisementRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Advertisement not found"));

        ad.setIsActive(!ad.getIsActive());
        return advertisementRepository.save(ad);
    }

    /**
     * Delete advertisement
     */
    public void deleteAdvertisement(Long id) {
        if (!advertisementRepository.existsById(id)) {
            throw new RuntimeException("Advertisement not found");
        }
        advertisementRepository.deleteById(id);
    }

    /**
     * Get ads for specific placement
     */
    public List<Advertisement> getAdsForPlacement(Advertisement.PlacementType placementType) {
        return advertisementRepository.findActiveAdsByPlacement(placementType, LocalDateTime.now());
    }

    /**
     * Get targeted ads for specific placement and user type
     */
    public List<Advertisement> getTargetedAds(Advertisement.PlacementType placementType, User user) {
        List<Advertisement.TargetAudience> audiences = determineUserAudiences(user);
        return advertisementRepository.findTargetedAds(placementType, audiences, LocalDateTime.now());
    }

    /**
     * Get a single random ad for placement
     */
    public Optional<Advertisement> getRandomAdForPlacement(Advertisement.PlacementType placementType) {
        List<Advertisement> ads = getAdsForPlacement(placementType);
        if (ads.isEmpty())
            return Optional.empty();

        // Simple random selection (can be enhanced with weighted selection based on
        // priority)
        int randomIndex = (int) (Math.random() * ads.size());
        return Optional.of(ads.get(randomIndex));
    }

    /**
     * Record ad impression
     */
    public void recordImpression(Long adId) {
        advertisementRepository.incrementImpressions(adId);
    }

    /**
     * Record ad click
     */
    public void recordClick(Long adId) {
        advertisementRepository.incrementClicks(adId);
    }

    /**
     * Get sponsor statistics
     */
    public SponsorStats getSponsorStats(Long sponsorId) {
        Long totalImpressions = advertisementRepository.getTotalImpressionsBySponsor(sponsorId);
        Long totalClicks = advertisementRepository.getTotalClicksBySponsor(sponsorId);
        Long activeAds = advertisementRepository.getActiveAdCountBySponsor(sponsorId);

        SponsorStats stats = new SponsorStats();
        stats.setSponsorId(sponsorId);
        stats.setTotalImpressions(totalImpressions != null ? totalImpressions : 0L);
        stats.setTotalClicks(totalClicks != null ? totalClicks : 0L);
        stats.setActiveAds(activeAds != null ? activeAds : 0L);
        stats.setClickThroughRate(stats.getTotalImpressions() > 0
                ? (stats.getTotalClicks().doubleValue() / stats.getTotalImpressions().doubleValue()) * 100
                : 0.0);

        return stats;
    }

    /**
     * Get all active ads
     */
    public List<Advertisement> getAllActiveAds() {
        return advertisementRepository.findActiveAds(LocalDateTime.now());
    }

    /**
     * Deactivate expired ads
     */
    public void deactivateExpiredAds() {
        List<Advertisement> expiredAds = advertisementRepository.findExpiredAds(LocalDateTime.now());
        for (Advertisement ad : expiredAds) {
            ad.setIsActive(false);
            advertisementRepository.save(ad);
        }
    }

    /**
     * Determine user audiences based on user profile and behavior
     */
    private List<Advertisement.TargetAudience> determineUserAudiences(User user) {
        List<Advertisement.TargetAudience> audiences = Arrays.asList(Advertisement.TargetAudience.ALL_USERS);

        if (user == null) {
            return audiences;
        }

        // Add more sophisticated audience targeting based on user behavior
        if (user.getTotalVotes() == 0) {
            audiences = Arrays.asList(
                    Advertisement.TargetAudience.ALL_USERS,
                    Advertisement.TargetAudience.FIRST_TIME_VOTERS,
                    Advertisement.TargetAudience.CASUAL_VIEWERS);
        } else if (user.getTotalVotes() > 10) {
            audiences = Arrays.asList(
                    Advertisement.TargetAudience.ALL_USERS,
                    Advertisement.TargetAudience.DEDICATED_FANS,
                    Advertisement.TargetAudience.REPEAT_VOTERS);
        } else {
            audiences = Arrays.asList(
                    Advertisement.TargetAudience.ALL_USERS,
                    Advertisement.TargetAudience.CASUAL_VIEWERS,
                    Advertisement.TargetAudience.REPEAT_VOTERS);
        }

        if (user.getRole() == User.Role.CONTESTANT) {
            audiences = Arrays.asList(
                    Advertisement.TargetAudience.ALL_USERS,
                    Advertisement.TargetAudience.CONTESTANTS);
        }

        return audiences;
    }

    /**
     * Inner class for sponsor statistics
     */
    public static class SponsorStats {
        private Long sponsorId;
        private Long totalImpressions;
        private Long totalClicks;
        private Long activeAds;
        private Double clickThroughRate;

        // Getters and setters
        public Long getSponsorId() {
            return sponsorId;
        }

        public void setSponsorId(Long sponsorId) {
            this.sponsorId = sponsorId;
        }

        public Long getTotalImpressions() {
            return totalImpressions;
        }

        public void setTotalImpressions(Long totalImpressions) {
            this.totalImpressions = totalImpressions;
        }

        public Long getTotalClicks() {
            return totalClicks;
        }

        public void setTotalClicks(Long totalClicks) {
            this.totalClicks = totalClicks;
        }

        public Long getActiveAds() {
            return activeAds;
        }

        public void setActiveAds(Long activeAds) {
            this.activeAds = activeAds;
        }

        public Double getClickThroughRate() {
            return clickThroughRate;
        }

        public void setClickThroughRate(Double clickThroughRate) {
            this.clickThroughRate = clickThroughRate;
        }
    }

}
