package com.votingSys.repository;

import com.votingSys.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {

    Optional<Vote> findByUserIdAndContestantId(Long userId, Long contestantId);

    boolean existsByUserIdAndContestantId(Long userId, Long contestantId);

    @Query("SELECT COUNT(v) FROM Vote v WHERE v.contestant.id = :contestantId")
    Long countVotesByContestantId(Long contestantId);

    @Query("SELECT COUNT(v) FROM Vote v WHERE v.user.id = :userId")
    Long countVotesByUserId(Long userId);
}
