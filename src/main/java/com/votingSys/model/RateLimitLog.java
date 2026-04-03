package com.votingSys.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "rate_limit_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RateLimitLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "identifier", nullable = false, length = 100)
    private String identifier; // IP address or user ID

    @Column(name = "identifier_type", nullable = false, length = 20)
    private String identifierType; // IP, USER_ID

    @Column(name = "action_type", nullable = false, length = 50)
    private String actionType; // VOTE, LOGIN, REGISTER

    @Column(name = "request_count", nullable = false)
    private Integer requestCount = 1;

    @Column(name = "window_start", nullable = false)
    private LocalDateTime windowStart;

    @Column(name = "window_end", nullable = false)
    private LocalDateTime windowEnd;

    @Column(name = "blocked", nullable = false)
    private Boolean blocked = false;

    @Column(name = "last_request", nullable = false)
    private LocalDateTime lastRequest = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        if (lastRequest == null) {
            lastRequest = LocalDateTime.now();
        }
        if (windowStart == null) {
            windowStart = LocalDateTime.now();
        }
        if (windowEnd == null) {
            windowEnd = windowStart.plusMinutes(60); // 1 hour window by default
        }
    }
}
