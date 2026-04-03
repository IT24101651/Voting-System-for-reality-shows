package com.votingSys.repository;

import com.votingSys.model.Show;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ShowRepository extends JpaRepository<Show, Long> {

    List<Show> findByStatus(Show.Status status);

    List<Show> findByStatusOrderByCreatedAtDesc(Show.Status status);

    Long countByStatus(Show.Status status);
}
