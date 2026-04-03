package com.votingSys.repository;

import com.votingSys.model.VotingHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface VotingHistoryRepository extends JpaRepository<VotingHistory, Long> {

    Page<VotingHistory> findByUserIdOrderByVoteTimestampDesc(Long userId, Pageable pageable);

    List<VotingHistory> findByUserIdOrderByVoteTimestampDesc(Long userId);

    Long countByUserId(Long userId);

    List<VotingHistory> findByUserIdAndShowId(Long userId, Long showId);

    @Query("SELECT vh FROM VotingHistory vh WHERE vh.user.id = :userId AND vh.voteTimestamp BETWEEN :startDate AND :endDate ORDER BY vh.voteTimestamp DESC")
    List<VotingHistory> findByUserIdAndDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT COUNT(vh) FROM VotingHistory vh WHERE vh.user.id = :userId AND vh.voteTimestamp >= :since")
    Long countRecentVotesByUser(Long userId, LocalDateTime since);

    @Query("SELECT vh.show.title, COUNT(vh) FROM VotingHistory vh WHERE vh.user.id = :userId GROUP BY vh.show.id, vh.show.title ORDER BY COUNT(vh) DESC")
    List<Object[]> findMostVotedShowsByUser(Long userId);

    Long countByVoteTimestampBetween(LocalDateTime startDate, LocalDateTime endDate);
}
