package com.votingSys.service;

import com.votingSys.model.Show;
import com.votingSys.repository.ShowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ShowService {

    @Autowired
    private ShowRepository showRepository;

    public Show createShow(String title, String description) {
        // 1. VALIDATE INPUT
        if (title == null || title.trim().isEmpty()) {
            throw new RuntimeException("Show title is required");
        }

        if (title.length() < 3 || title.length() > 100) {
            throw new RuntimeException("Show title must be 3-100 characters");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new RuntimeException("Show description is required");
        }

        if (description.length() < 10) {
            throw new RuntimeException("Show description must be at least 10 characters");
        }

        // 2. CHECK FOR DUPLICATE TITLES
        if (existsByTitle(title.trim())) {
            throw new RuntimeException("A show with this title already exists");
        }

        // 3. CREATE SHOW
        Show show = new Show();
        show.setTitle(title.trim());
        show.setDescription(description.trim());
        show.setStatus(Show.Status.ACTIVE);
        show.setCreatedAt(java.time.LocalDateTime.now());

        return showRepository.save(show);
    }

    public List<Show> getAllShows() {
        return showRepository.findAll();
    }

    public List<Show> getActiveShows() {
        try {
            return showRepository.findByStatusOrderByCreatedAtDesc(Show.Status.ACTIVE);
        } catch (Exception e) {
            // Fallback to simple query if ordering fails
            System.err.println("Error with ordered query, falling back to simple query: " + e.getMessage());
            return showRepository.findByStatus(Show.Status.ACTIVE);
        }
    }

    public List<Show> getCompletedShows() {
        try {
            return showRepository.findByStatusOrderByCreatedAtDesc(Show.Status.COMPLETED);
        } catch (Exception e) {
            // Fallback to simple query if ordering fails
            System.err.println("Error with ordered query, falling back to simple query: " + e.getMessage());
            return showRepository.findByStatus(Show.Status.COMPLETED);
        }
    }

    public Optional<Show> getShowById(Long id) {
        return showRepository.findById(id);
    }

    public Show updateShow(Long id, String title, String description) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        show.setTitle(title);
        show.setDescription(description);

        return showRepository.save(show);
    }

    public void completeShow(Long id) {
        Show show = showRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        show.setStatus(Show.Status.COMPLETED);
        showRepository.save(show);
    }

    public void deleteShow(Long id) {
        if (!showRepository.existsById(id)) {
            throw new RuntimeException("Show not found");
        }
        showRepository.deleteById(id);
    }

    public boolean existsByTitle(String title) {
        return showRepository.findAll().stream()
                .anyMatch(show -> show.getTitle().equals(title));
    }

    public List<Show> getShowsByContestantUserId(Long userId) {
        return showRepository.findAll().stream()
                .filter(show -> show.getContestants() != null)
                .filter(show -> show.getContestants().stream()
                        .anyMatch(contestant -> contestant.getUserId() != null &&
                                contestant.getUserId().equals(userId)))
                .toList();
    }
}
