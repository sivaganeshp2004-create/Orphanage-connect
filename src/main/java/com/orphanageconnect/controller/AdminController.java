package com.orphanageconnect.controller;

import com.orphanageconnect.dto.AdminStatsDto;
import com.orphanageconnect.entity.Orphanage;
import com.orphanageconnect.entity.OrphanageRequest;
import com.orphanageconnect.entity.User;
import com.orphanageconnect.enums.RequestStatus;
import com.orphanageconnect.exception.ResourceNotFoundException;
import com.orphanageconnect.service.FileStorageService;
import com.orphanageconnect.service.OrphanageRequestService;
import com.orphanageconnect.service.OrphanageService;
import com.orphanageconnect.service.UserService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final OrphanageRequestService requestService;
    private final OrphanageService orphanageService;
    private final UserService userService;
    private final FileStorageService fileStorageService;

    public AdminController(OrphanageRequestService requestService,
                           OrphanageService orphanageService,
                           UserService userService,
                           FileStorageService fileStorageService) {
        this.requestService = requestService;
        this.orphanageService = orphanageService;
        this.userService = userService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        AdminStatsDto stats = requestService.getAdminStats();
        List<OrphanageRequest> pendingRequests = requestService.getRequestsByStatus(RequestStatus.PENDING);
        List<Orphanage> approvedOrphanages = orphanageService.getAllApprovedOrphanages();

        model.addAttribute("stats", stats);
        model.addAttribute("pendingRequests", pendingRequests);
        model.addAttribute("approvedOrphanages", approvedOrphanages);
        return "admin/dashboard";
    }

    @GetMapping("/requests")
    public String viewRequests(@RequestParam(value = "status", required = false) String status, Model model) {
        List<OrphanageRequest> requests;
        if (status != null && !status.trim().isEmpty()) {
            try {
                RequestStatus reqStatus = RequestStatus.valueOf(status.trim().toUpperCase());
                requests = requestService.getRequestsByStatus(reqStatus);
                model.addAttribute("currentFilter", reqStatus.name());
            } catch (IllegalArgumentException ex) {
                requests = requestService.getAllRequests();
                model.addAttribute("currentFilter", "ALL");
            }
        } else {
            requests = requestService.getAllRequests();
            model.addAttribute("currentFilter", "ALL");
        }

        model.addAttribute("requests", requests);
        return "admin/requests";
    }

    @GetMapping("/requests/{id}")
    public String reviewRequest(@PathVariable("id") Long id, Model model) {
        OrphanageRequest request = requestService.getRequestById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission request not found with ID: " + id));

        model.addAttribute("req", request);
        return "admin/review-request";
    }

    @GetMapping("/requests/{id}/document")
    public ResponseEntity<Resource> downloadSupportingDocument(@PathVariable("id") Long id) {
        OrphanageRequest request = requestService.getRequestById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Submission request not found with ID: " + id));

        if (request.getSupportingDocumentPath() == null || request.getSupportingDocumentPath().trim().isEmpty()) {
            throw new ResourceNotFoundException("No supporting document uploaded for request ID: " + id);
        }

        Resource resource = fileStorageService.loadPrivateDocumentAsResource(request.getSupportingDocumentPath());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @PostMapping("/requests/{id}/approve")
    public String approveRequest(@PathVariable("id") Long id,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        User adminUser = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Admin user not found"));

        try {
            Orphanage orphanage = requestService.approveRequest(id, adminUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Request approved successfully! \"" + orphanage.getOrphanageName() + "\" is now published in the public directory.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Approval failed: " + ex.getMessage());
        }

        return "redirect:/admin/dashboard";
    }

    @PostMapping("/requests/{id}/reject")
    public String rejectRequest(@PathVariable("id") Long id,
                                @RequestParam(value = "reason", required = false) String reason,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        User adminUser = userService.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Admin user not found"));

        try {
            requestService.rejectRequest(id, reason, adminUser);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Request ID #" + id + " has been rejected with the recorded reason.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Rejection failed: " + ex.getMessage());
        }

        return "redirect:/admin/dashboard";
    }

    @GetMapping("/orphanages")
    public String manageOrphanages(Model model) {
        model.addAttribute("orphanages", orphanageService.getAllApprovedOrphanages());
        return "admin/orphanages";
    }

    @PostMapping("/orphanages/{id}/delete")
    public String deleteOrphanage(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
        try {
            orphanageService.deleteOrphanage(id);
            redirectAttributes.addFlashAttribute("successMessage", "Orphanage listing removed successfully.");
        } catch (Exception ex) {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to delete orphanage: " + ex.getMessage());
        }
        return "redirect:/admin/orphanages";
    }

    @GetMapping("/users")
    public String manageUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }
}
