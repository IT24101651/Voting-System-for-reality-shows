package com.votingSys.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "winners")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Winner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "show_id", nullable = false)
    private Show show;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contestant_id", nullable = false)
    private Contestant contestant;

    @Column(name = "winning_votes", nullable = false)
    private Integer winningVotes;

    @Column(name = "total_votes", nullable = false)
    private Integer totalVotes;

    @Column(name = "winning_percentage", nullable = false)
    private Double winningPercentage;

    @Column(name = "announced_at", nullable = false)
    private LocalDateTime announcedAt;

    @Column(name = "announcement_method")
    private String announcementMethod = "AUTOMATIC";

    @PrePersist
    protected void onCreate() {
        if (announcedAt == null) {
            announcedAt = LocalDateTime.now();
        }
    }
}
