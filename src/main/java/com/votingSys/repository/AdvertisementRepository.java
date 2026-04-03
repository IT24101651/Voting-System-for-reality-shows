package com.votingSys.repository;

import com.votingSys.model.Advertisement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AdvertisementRepository extends JpaRepository<Advertisement, Long> {

    List<Advertisement> findBySponsorId(Long sponsorId);

    List<Advertisement> findBySponsorIdAndIsActive(Long sponsorId, Boolean isActive);

    List<Advertisement> findByPlacementTypeAndIsActive(Advertisement.PlacementType placementType, Boolean isActive);

    List<Advertisement> findByTargetAudienceAndIsActive(Advertisement.TargetAudience targetAudience, Boolean isActive);

    @Query("SELECT a FROM Advertisement a WHERE a.isActive = true AND " +
            "(a.startDate IS NULL OR a.startDate <= :now) AND " +
            "(a.endDate IS NULL OR a.endDate >= :now) " +
            "ORDER BY a.priority DESC, a.createdAt DESC")
    List<Advertisement> findActiveAds(@Param("now") LocalDateTime now);

    @Query("SELECT a FROM Advertisement a WHERE a.isActive = true AND " +
            "a.placementType = :placementType AND " +
            "(a.startDate IS NULL OR a.startDate <= :now) AND " +
            "(a.endDate IS NULL OR a.endDate >= :now) " +
            "ORDER BY a.priority DESC, a.createdAt DESC")
    List<Advertisement> findActiveAdsByPlacement(@Param("placementType") Advertisement.PlacementType placementType,
                                                 @Param("now") LocalDateTime now);

    @Query("SELECT a FROM Advertisement a WHERE a.isActive = true AND " +
            "a.placementType = :placementType AND " +
            "a.targetAudience IN (:audiences) AND " +
            "(a.startDate IS NULL OR a.startDate <= :now) AND " +
            "(a.endDate IS NULL OR a.endDate >= :now) " +
            "ORDER BY a.priority DESC, a.createdAt DESC")
    List<Advertisement> findTargetedAds(@Param("placementType") Advertisement.PlacementType placementType,
                                        @Param("audiences") List<Advertisement.TargetAudience> audiences,
                                        @Param("now") LocalDateTime now);

    @Modifying
    @Transactional
    @Query("UPDATE Advertisement a SET a.impressions = a.impressions + 1 WHERE a.id = :adId")
    void incrementImpressions(@Param("adId") Long adId);

    @Modifying
    @Transactional
    @Query("UPDATE Advertisement a SET a.clicks = a.clicks + 1 WHERE a.id = :adId")
    void incrementClicks(@Param("adId") Long adId);

    @Query("SELECT SUM(a.impressions) FROM Advertisement a WHERE a.sponsorId = :sponsorId")
    Long getTotalImpressionsBySponsor(@Param("sponsorId") Long sponsorId);

    @Query("SELECT SUM(a.clicks) FROM Advertisement a WHERE a.sponsorId = :sponsorId")
    Long getTotalClicksBySponsor(@Param("sponsorId") Long sponsorId);

    @Query("SELECT COUNT(a) FROM Advertisement a WHERE a.sponsorId = :sponsorId AND a.isActive = true")
    Long getActiveAdCountBySponsor(@Param("sponsorId") Long sponsorId);

    List<Advertisement> findByIsActiveOrderByCreatedAtDesc(Boolean isActive);

    @Query("SELECT a FROM Advertisement a WHERE " +
            "(a.endDate IS NOT NULL AND a.endDate < :now) OR " +
            "(a.budget IS NOT NULL AND (a.clicks * a.costPerClick) >= a.budget)")
    List<Advertisement> findExpiredAds(@Param("now") LocalDateTime now);
}
