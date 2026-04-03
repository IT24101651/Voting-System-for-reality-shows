package com.votingSys.service;

import com.votingSys.model.Contestant;
import com.votingSys.model.Show;
import com.votingSys.repository.ContestantRepository;
import com.votingSys.repository.ShowRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ContestantService {

    @Autowired
    private ContestantRepository contestantRepository;

    @Autowired
    private ShowRepository showRepository;

    public Contestant createContestant(Long showId, String name, String description, String imageUrl) {
        // 1. VALIDATE INPUT
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("Contestant name is required");
        }

        if (name.length() < 2 || name.length() > 100) {
            throw new RuntimeException("Contestant name must be 2-100 characters");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new RuntimeException("Contestant description is required");
        }

        if (description.length() < 10) {
            throw new RuntimeException("Contestant description must be at least 10 characters");
        }

        // 2. VALIDATE SHOW EXISTS
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        // 3. CREATE CONTESTANT
        Contestant contestant = new Contestant();
        contestant.setShow(show);
        contestant.setName(name.trim());
        contestant.setDescription(description.trim());
        contestant.setImageUrl(imageUrl != null ? imageUrl.trim() : null);
        contestant.setIsActive(true);
        contestant.setVoteCount(0L);

        return contestantRepository.save(contestant);
    }

    public List<Contestant> getContestantsByShow(Long showId) {
        return contestantRepository.findByShowId(showId);
    }

    public List<Contestant> getActiveContestantsByShow(Long showId) {
        return contestantRepository.findByShowIdAndIsActive(showId, true);
    }

    public List<Contestant> getContestantsByShowOrderByVotes(Long showId) {
        return contestantRepository.findActiveContestantsByShowOrderByVotes(showId);
    }

    public Optional<Contestant> getContestantById(Long id) {
        return contestantRepository.findById(id);
    }

    public Contestant updateContestant(Long id, String name, String description, String imageUrl) {
        Contestant contestant = contestantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contestant not found"));

        contestant.setName(name);
        contestant.setDescription(description);
        contestant.setImageUrl(imageUrl);

        return contestantRepository.save(contestant);
    }

    public void eliminateContestant(Long id) {
        Contestant contestant = contestantRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Contestant not found"));

        contestant.setIsActive(false);
        contestantRepository.save(contestant);
    }

    public void incrementVoteCount(Long contestantId) {
        Contestant contestant = contestantRepository.findById(contestantId)
                .orElseThrow(() -> new RuntimeException("Contestant not found"));

        contestant.setVoteCount(contestant.getVoteCount() + 1);
        contestantRepository.save(contestant);
    }

    public void deleteContestant(Long id) {
        if (!contestantRepository.existsById(id)) {
            throw new RuntimeException("Contestant not found");
        }
        contestantRepository.deleteById(id);
    }

    public List<Contestant> findByUserId(Long userId) {
        return contestantRepository.findByUserId(userId);
    }

    public Contestant save(Contestant contestant) {
        return contestantRepository.save(contestant);
    }

    public long getTotalVotesForShow(Long showId) {
        try {
            List<Contestant> contestants = contestantRepository.findByShowId(showId);
            return contestants.stream()
                    .mapToLong(contestant -> contestant.getVoteCount() != null ? contestant.getVoteCount() : 0L)
                    .sum();
        } catch (Exception e) {
            // Return 0 if there's any error
            return 0L;
        }
    }

    public Optional<Contestant> findById(Long id) {
        return contestantRepository.findById(id);
    }

    public Contestant createContestantWithUser(Long showId, Long userId, String name, String description, String bio, String imageUrl) {
        // 1. VALIDATE INPUT
        if (name == null || name.trim().isEmpty()) {
            throw new RuntimeException("Contestant name is required");
        }

        if (name.length() < 2 || name.length() > 100) {
            throw new RuntimeException("Contestant name must be 2-100 characters");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new RuntimeException("Contestant description is required");
        }

        if (description.length() < 10) {
            throw new RuntimeException("Contestant description must be at least 10 characters");
        }

        // 2. VALIDATE SHOW EXISTS
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new RuntimeException("Show not found"));

        // 3. CREATE CONTESTANT
        Contestant contestant = new Contestant();
        contestant.setShow(show);
        contestant.setUserId(userId);
        contestant.setName(name.trim());
        contestant.setDescription(description.trim());
        contestant.setBio(bio != null ? bio.trim() : null);
        contestant.setImageUrl(imageUrl != null ? imageUrl.trim() : null);
        contestant.setVoteCount(0L);
        contestant.setIsActive(true);

        return contestantRepository.save(contestant);
    }
}
