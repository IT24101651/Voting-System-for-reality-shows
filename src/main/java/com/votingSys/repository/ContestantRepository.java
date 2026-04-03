package com.votingSys.repository;

import com.votingSys.model.Contestant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContestantRepository extends JpaRepository<Contestant, Long> {

    List<Contestant> findByShowIdAndIsActive(Long showId, Boolean isActive);

    List<Contestant> findByShowId(Long showId);

    @Query("SELECT c FROM Contestant c WHERE c.show.id = :showId AND c.isActive = true ORDER BY c.voteCount DESC")
    List<Contestant> findActiveContestantsByShowOrderByVotes(Long showId);

    List<Contestant> findByUserId(Long userId);
}
