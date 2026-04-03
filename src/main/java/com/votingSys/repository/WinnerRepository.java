package com.votingSys.repository;

import com.votingSys.model.Winner;
import com.votingSys.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WinnerRepository extends JpaRepository<Winner, Long> {

    /**
     * Find winner by show
     */
    Optional<Winner> findByShow(Show show);

    /**
     * Find winner by show ID
     */
    @Query("SELECT w FROM Winner w WHERE w.show.id = :showId")
    Optional<Winner> findByShowId(@Param("showId") Long showId);

    /**
     * Find all winners ordered by announcement date
     */
    List<Winner> findAllByOrderByAnnouncedAtDesc();

    /**
     * Check if show already has a winner
     */
    boolean existsByShow(Show show);

    /**
     * Get recent winners (last 10)
     */
    @Query(value = "SELECT * FROM winners ORDER BY announced_at DESC LIMIT 10", nativeQuery = true)
    List<Winner> findRecentWinners();

    /**
     * Get winners by announcement method
     */
    List<Winner> findByAnnouncementMethod(String announcementMethod);
}
