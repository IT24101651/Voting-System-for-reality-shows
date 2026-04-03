package com.votingSys.controller;

import com.votingSys.service.AdService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ads")
public class AdApiController {

    @Autowired
    private AdService adService;

    /**
     * Record ad impression
     */
    @PostMapping("/{adId}/impression")
    public ResponseEntity<String> recordImpression(@PathVariable Long adId) {
        try {
            adService.recordImpression(adId);
            return ResponseEntity.ok("Impression recorded");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to record impression");
        }
    }

    /**
     * Record ad click
     */
    @PostMapping("/{adId}/click")
    public ResponseEntity<String> recordClick(@PathVariable Long adId) {
        try {
            adService.recordClick(adId);
            return ResponseEntity.ok("Click recorded");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to record click");
        }
    }
}
