package com.votingSys.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "advertisements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Advertisement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(name = "click_url", length = 500)
    private String clickUrl;

    @Column(name = "sponsor_id", nullable = false)
    private Long sponsorId;

    @Column(name = "placement_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private PlacementType placementType;

    @Column(name = "target_audience")
    @Enumerated(EnumType.STRING)
    private TargetAudience targetAudience;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "start_date")
    private LocalDateTime startDate;

    @Column(name = "end_date")
    private LocalDateTime endDate;

    @Column(name = "impressions")
    private Long impressions = 0L;

    @Column(name = "clicks")
    private Long clicks = 0L;

    @Column(name = "budget")
    private Double budget;

    @Column(name = "cost_per_click")
    private Double costPerClick;

    @Column(name = "priority")
    private Integer priority = 1;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    public enum PlacementType {
        BANNER_TOP,
        BANNER_BOTTOM,
        SIDEBAR,
        VOTING_MODAL,
        RESULTS_PAGE,
        CONTESTANT_PAGE,
        HOMEPAGE
    }

    public enum TargetAudience {
        ALL_USERS,
        CASUAL_VIEWERS,
        DEDICATED_FANS,
        CONTESTANTS,
        FIRST_TIME_VOTERS,
        REPEAT_VOTERS
    }

    // Calculated fields
    public double getClickThroughRate() {
        if (impressions == 0) return 0.0;
        return (clicks.doubleValue() / impressions.doubleValue()) * 100;
    }

    public double getTotalCost() {
        if (costPerClick == null || clicks == null) return 0.0;
        return costPerClick * clicks;
    }

    public boolean isCurrentlyActive() {
        if (!isActive) return false;
        LocalDateTime now = LocalDateTime.now();

        if (startDate != null && now.isBefore(startDate)) return false;
        if (endDate != null && now.isAfter(endDate)) return false;

        return true;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
