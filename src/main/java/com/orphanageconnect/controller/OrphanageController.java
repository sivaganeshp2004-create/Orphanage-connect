package com.orphanageconnect.controller;

import com.orphanageconnect.entity.Orphanage;
import com.orphanageconnect.enums.TamilNaduDistrict;
import com.orphanageconnect.exception.ResourceNotFoundException;
import com.orphanageconnect.service.OrphanageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Controller
public class OrphanageController {

    private final OrphanageService orphanageService;

    public OrphanageController(OrphanageService orphanageService) {
        this.orphanageService = orphanageService;
    }

    @GetMapping("/orphanages")
    public String listOrphanages(@RequestParam(value = "district", required = false) String district,
                                 @RequestParam(value = "keyword", required = false) String keyword,
                                 Model model) {
        List<Orphanage> orphanages = orphanageService.searchOrphanages(district, keyword);

        model.addAttribute("orphanages", orphanages);
        model.addAttribute("selectedDistrict", district != null ? district.trim() : "");
        model.addAttribute("keyword", keyword != null ? keyword.trim() : "");
        model.addAttribute("districts", TamilNaduDistrict.getAllDistricts());
        model.addAttribute("totalFound", orphanages.size());

        return "orphanages/list";
    }

    @GetMapping("/orphanages/{id}")
    public String orphanageDetails(@PathVariable("id") Long id, Model model) {
        Orphanage orphanage = orphanageService.getOrphanageById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Approved orphanage not found with ID: " + id));

        model.addAttribute("orphanage", orphanage);

        // Generate clean UPI payment link if UPI ID is present
        if (orphanage.getUpiId() != null && !orphanage.getUpiId().trim().isEmpty()) {
            String encodedName = URLEncoder.encode(orphanage.getOrphanageName(), StandardCharsets.UTF_8);
            String upiUrl = "upi://pay?pa=" + orphanage.getUpiId().trim() +
                    "&pn=" + encodedName +
                    "&cu=INR";
            model.addAttribute("upiPaymentUrl", upiUrl);
        }

        // Generate Google Maps link from address
        if (orphanage.getAddress() != null && !orphanage.getAddress().trim().isEmpty()) {
            String encodedQuery = URLEncoder.encode(orphanage.getOrphanageName() + ", " + orphanage.getAddress(), StandardCharsets.UTF_8);
            model.addAttribute("mapsUrl", "https://www.google.com/maps/search/?api=1&query=" + encodedQuery);
        }

        return "orphanages/details";
    }
}
