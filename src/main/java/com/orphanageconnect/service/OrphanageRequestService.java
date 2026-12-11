package com.orphanageconnect.service;

import com.orphanageconnect.dto.AdminStatsDto;
import com.orphanageconnect.dto.OrphanageSubmissionDto;
import com.orphanageconnect.entity.Orphanage;
import com.orphanageconnect.entity.OrphanageRequest;
import com.orphanageconnect.entity.User;
import com.orphanageconnect.enums.RequestStatus;

import java.util.List;
import java.util.Optional;

public interface OrphanageRequestService {

    OrphanageRequest submitRequest(OrphanageSubmissionDto dto, User user);

    List<OrphanageRequest> getUserRequests(User user);

    List<OrphanageRequest> getAllRequests();

    List<OrphanageRequest> getRequestsByStatus(RequestStatus status);

    Optional<OrphanageRequest> getRequestById(Long id);

    Orphanage approveRequest(Long requestId, User adminUser);

    OrphanageRequest rejectRequest(Long requestId, String reason, User adminUser);

    AdminStatsDto getAdminStats();
}
