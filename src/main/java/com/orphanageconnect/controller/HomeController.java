package com.orphanageconnect.controller;

import com.orphanageconnect.service.OrphanageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final OrphanageService orphanageService;

    public HomeController(OrphanageService orphanageService) {
        this.orphanageService = orphanageService;
    }

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("featuredOrphanages", orphanageService.getFeaturedOrphanages());
        model.addAttribute("totalOrphanages", orphanageService.countTotalApprovedOrphanages());
        model.addAttribute("districtSummaries", orphanageService.getDistrictSummaries());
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
