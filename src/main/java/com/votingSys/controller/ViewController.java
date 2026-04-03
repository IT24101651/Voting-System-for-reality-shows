package com.votingSys.controller;

import com.votingSys.service.ShowService;
import com.votingSys.service.AdService;
import com.votingSys.model.Advertisement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Optional;

@Controller
public class ViewController {

    @Autowired
    private ShowService showService;

    @Autowired
    private AdService adService;

    @GetMapping("/")
    public String home(Model model) {
        // Get active shows for the home page
        model.addAttribute("activeShows", showService.getActiveShows());

        // Add homepage ad
        Optional<Advertisement> homepageAd = adService.getRandomAdForPlacement(Advertisement.PlacementType.HOMEPAGE);
        homepageAd.ifPresent(ad -> model.addAttribute("homepageAd", ad));

        return "index";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }
}
