package com.orphanageconnect.controller;

import com.orphanageconnect.entity.OrphanageRequest;
import com.orphanageconnect.entity.User;
import com.orphanageconnect.enums.TamilNaduDistrict;
import com.orphanageconnect.service.OrphanageRequestService;
import com.orphanageconnect.service.OrphanageService;
import com.orphanageconnect.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {

    private final UserService userService;
    private final OrphanageRequestService requestService;
    private final OrphanageService orphanageService;

    public DashboardController(UserService userService,
                               OrphanageRequestService requestService,
                               OrphanageService orphanageService) {
        this.userService = userService;
        this.requestService = requestService;
        this.orphanageService = orphanageService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            User user = userService.findByEmail(authentication.getName()).orElse(null);
            if (user != null) {
                model.addAttribute("currentUser", user);
                List<OrphanageRequest> userRequests = requestService.getUserRequests(user);
                model.addAttribute("userRequests", userRequests);
                model.addAttribute("requestCount", userRequests.size());
            }
        }

        model.addAttribute("districts", TamilNaduDistrict.getAllDistricts());
        model.addAttribute("totalApproved", orphanageService.countTotalApprovedOrphanages());
        return "dashboard/user-dashboard";
    }
}
