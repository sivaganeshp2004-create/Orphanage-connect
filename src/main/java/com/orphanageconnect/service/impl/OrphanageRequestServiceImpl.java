package com.orphanageconnect.service.impl;

import com.orphanageconnect.dto.AdminStatsDto;
import com.orphanageconnect.dto.OrphanageSubmissionDto;
import com.orphanageconnect.entity.Orphanage;
import com.orphanageconnect.entity.OrphanageRequest;
import com.orphanageconnect.entity.User;
import com.orphanageconnect.enums.RequestStatus;
import com.orphanageconnect.exception.ResourceNotFoundException;
import com.orphanageconnect.repository.OrphanageRepository;
import com.orphanageconnect.repository.OrphanageRequestRepository;
import com.orphanageconnect.repository.UserRepository;
import com.orphanageconnect.service.FileStorageService;
import com.orphanageconnect.service.OrphanageRequestService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrphanageRequestServiceImpl implements OrphanageRequestService {

    private final OrphanageRequestRepository requestRepository;
    private final OrphanageRepository orphanageRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public OrphanageRequestServiceImpl(OrphanageRequestRepository requestRepository,
                                       OrphanageRepository orphanageRepository,
                                       UserRepository userRepository,
                                       FileStorageService fileStorageService) {
        this.requestRepository = requestRepository;
        this.orphanageRepository = orphanageRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @Override
    public OrphanageRequest submitRequest(OrphanageSubmissionDto dto, User user) {
        OrphanageRequest request = new OrphanageRequest();
        request.setSubmittedBy(user);
        request.setOrphanageName(dto.getOrphanageName().trim());
        request.setDistrict(dto.getDistrict().trim());
        request.setAddress(dto.getAddress().trim());
        request.setContact(dto.getContact().trim());
        request.setEmail(dto.getEmail() != null ? dto.getEmail().trim() : null);
        request.setDescription(dto.getDescription().trim());
        request.setChildrenCount(dto.getChildrenCount());
        request.setBankName(dto.getBankName().trim());
        request.setAccountNumber(dto.getAccountNumber().trim());
        request.setIfscCode(dto.getIfscCode().trim());
        request.setUpiId(dto.getUpiId().trim());
        request.setStatus(RequestStatus.PENDING);
        request.setSubmittedAt(LocalDateTime.now());

        if (dto.getQrCodeImage() != null && !dto.getQrCodeImage().isEmpty()) {
            String qrFilename = fileStorageService.storePublicImage(dto.getQrCodeImage());
            request.setQrImagePath(qrFilename);
        }

        if (dto.getSupportingDocument() != null && !dto.getSupportingDocument().isEmpty()) {
            String docFilename = fileStorageService.storePrivateDocument(dto.getSupportingDocument());
            request.setSupportingDocumentPath(docFilename);
        }

        return requestRepository.save(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrphanageRequest> getUserRequests(User user) {
        return requestRepository.findBySubmittedByOrderBySubmittedAtDesc(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrphanageRequest> getAllRequests() {
        return requestRepository.findAllByOrderBySubmittedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrphanageRequest> getRequestsByStatus(RequestStatus status) {
        return requestRepository.findByStatusOrderBySubmittedAtDesc(status);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<OrphanageRequest> getRequestById(Long id) {
        return requestRepository.findById(id);
    }

    @Override
    public Orphanage approveRequest(Long requestId, User adminUser) {
        OrphanageRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found with id: " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be approved. Current status: " + request.getStatus());
        }

        request.setStatus(RequestStatus.APPROVED);
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(adminUser);
        requestRepository.save(request);

        Orphanage orphanage = new Orphanage();
        orphanage.setOrphanageName(request.getOrphanageName());
        orphanage.setDistrict(request.getDistrict());
        orphanage.setAddress(request.getAddress());
        orphanage.setContact(request.getContact());
        orphanage.setEmail(request.getEmail());
        orphanage.setDescription(request.getDescription());
        orphanage.setChildrenCount(request.getChildrenCount());
        orphanage.setBankName(request.getBankName());
        orphanage.setAccountNumber(request.getAccountNumber());
        orphanage.setIfscCode(request.getIfscCode());
        orphanage.setUpiId(request.getUpiId());
        orphanage.setQrImagePath(request.getQrImagePath());
        orphanage.setApproved(true);
        orphanage.setCreatedAt(LocalDateTime.now());
        orphanage.setUpdatedAt(LocalDateTime.now());

        return orphanageRepository.save(orphanage);
    }

    @Override
    public OrphanageRequest rejectRequest(Long requestId, String reason, User adminUser) {
        OrphanageRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found with id: " + requestId));

        if (request.getStatus() != RequestStatus.PENDING) {
            throw new IllegalStateException("Only pending requests can be rejected. Current status: " + request.getStatus());
        }

        request.setStatus(RequestStatus.REJECTED);
        request.setRejectionReason(reason != null && !reason.trim().isEmpty() ? reason.trim() : "Rejected by administrator.");
        request.setReviewedAt(LocalDateTime.now());
        request.setReviewedBy(adminUser);

        return requestRepository.save(request);
    }

    @Override
    @Transactional(readOnly = true)
    public AdminStatsDto getAdminStats() {
        long totalUsers = userRepository.count();
        long totalApproved = orphanageRepository.countByApprovedTrue();
        long pending = requestRepository.countByStatus(RequestStatus.PENDING);
        long rejected = requestRepository.countByStatus(RequestStatus.REJECTED);

        return new AdminStatsDto(totalUsers, totalApproved, pending, rejected);
    }
}
