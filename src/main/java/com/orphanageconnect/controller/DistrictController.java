package com.orphanageconnect.controller;

import com.orphanageconnect.dto.DistrictSummaryDto;
import com.orphanageconnect.service.OrphanageService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DistrictController {

    private final OrphanageService orphanageService;

    public DistrictController(OrphanageService orphanageService) {
        this.orphanageService = orphanageService;
    }

    @GetMapping("/districts")
    public String selectDistrict(Model model) {
        List<DistrictSummaryDto> summaries = orphanageService.getDistrictSummaries();
        model.addAttribute("districtSummaries", summaries);
        model.addAttribute("totalDistricts", summaries.size());
        return "districts/select-district";
    }
}
