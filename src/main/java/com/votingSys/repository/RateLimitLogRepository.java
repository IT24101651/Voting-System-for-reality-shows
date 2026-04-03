package com.votingSys.repository;

import com.votingSys.model.RateLimitLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RateLimitLogRepository extends JpaRepository<RateLimitLog, Long> {

    Optional<RateLimitLog> findByIdentifierAndIdentifierTypeAndActionTypeAndWindowEndAfter(
            String identifier, String identifierType, String actionType, LocalDateTime now);

    List<RateLimitLog> findByIdentifierAndIdentifierTypeAndWindowEndAfter(
            String identifier, String identifierType, LocalDateTime now);

    List<RateLimitLog> findByBlockedTrueAndWindowEndAfter(LocalDateTime now);

    @Query("DELETE FROM RateLimitLog r WHERE r.windowEnd < :cutoff")
    void deleteExpiredLogs(LocalDateTime cutoff);

    Long countByBlockedTrueAndLastRequestAfter(LocalDateTime since);

    @Query("SELECT r.identifier, SUM(r.requestCount) FROM RateLimitLog r WHERE r.lastRequest >= :since GROUP BY r.identifier ORDER BY SUM(r.requestCount) DESC")
    List<Object[]> findTopRequesters(LocalDateTime since);
}
