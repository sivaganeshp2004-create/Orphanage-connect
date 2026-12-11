package com.orphanageconnect.controller;

import com.orphanageconnect.dto.OrphanageSubmissionDto;
import com.orphanageconnect.entity.OrphanageRequest;
import com.orphanageconnect.entity.User;
import com.orphanageconnect.enums.TamilNaduDistrict;
import com.orphanageconnect.exception.FileStorageException;
import com.orphanageconnect.service.OrphanageRequestService;
import com.orphanageconnect.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class OrphanageSubmissionController {

    private final OrphanageRequestService requestService;
    private final UserService userService;

    public OrphanageSubmissionController(OrphanageRequestService requestService, UserService userService) {
        this.requestService = requestService;
        this.userService = userService;
    }

    @GetMapping("/submit-orphanage")
    public String showSubmissionForm(Model model) {
        if (!model.containsAttribute("submissionDto")) {
            model.addAttribute("submissionDto", new OrphanageSubmissionDto());
        }
        model.addAttribute("districts", TamilNaduDistrict.getAllDistricts());
        return "requests/submit";
    }

    @PostMapping("/submit-orphanage")
    public String submitOrphanage(@Valid @ModelAttribute("submissionDto") OrphanageSubmissionDto dto,
                                  BindingResult bindingResult,
                                  Authentication authentication,
                                  RedirectAttributes redirectAttributes,
                                  Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("districts", TamilNaduDistrict.getAllDistricts());
            return "requests/submit";
        }

        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));

        try {
            requestService.submitRequest(dto, user);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Orphanage submission received successfully! Our administrators will review the details and verify documents before publishing.");
            return "redirect:/my-requests";
        } catch (FileStorageException ex) {
            model.addAttribute("districts", TamilNaduDistrict.getAllDistricts());
            model.addAttribute("fileError", ex.getMessage());
            return "requests/submit";
        }
    }

    @GetMapping("/my-requests")
    public String myRequests(Authentication authentication, Model model) {
        User user = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));

        List<OrphanageRequest> requests = requestService.getUserRequests(user);
        model.addAttribute("requests", requests);
        return "requests/my-requests";
    }
}
