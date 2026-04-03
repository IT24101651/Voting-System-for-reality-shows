package com.votingSys.repository;

import com.votingSys.model.FraudDetectionLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface FraudDetectionLogRepository extends JpaRepository<FraudDetectionLog, Long> {

    List<FraudDetectionLog> findByIpAddressAndTimestampAfter(String ipAddress, LocalDateTime since);

    List<FraudDetectionLog> findByUserIdAndTimestampAfter(Long userId, LocalDateTime since);

    Page<FraudDetectionLog> findByRiskLevelOrderByTimestampDesc(FraudDetectionLog.RiskLevel riskLevel, Pageable pageable);

    Page<FraudDetectionLog> findByBlockedTrueOrderByTimestampDesc(Pageable pageable);

    Long countByIpAddressAndActionTypeAndTimestampAfter(String ipAddress, String actionType, LocalDateTime since);

    Long countByUserIdAndActionTypeAndTimestampAfter(Long userId, String actionType, LocalDateTime since);

    @Query("SELECT f.ipAddress, COUNT(f) as count FROM FraudDetectionLog f WHERE f.timestamp >= :since GROUP BY f.ipAddress ORDER BY count DESC")
    List<Object[]> findTopSuspiciousIPs(LocalDateTime since, Pageable pageable);

    @Query("SELECT f.countryCode, COUNT(f) as count FROM FraudDetectionLog f WHERE f.timestamp >= :since AND f.countryCode IS NOT NULL GROUP BY f.countryCode ORDER BY count DESC")
    List<Object[]> findVotesByCountry(LocalDateTime since);

    Long countByRiskLevelAndTimestampAfter(FraudDetectionLog.RiskLevel riskLevel, LocalDateTime since);

    Long countByBlockedTrueAndTimestampAfter(LocalDateTime since);
}
