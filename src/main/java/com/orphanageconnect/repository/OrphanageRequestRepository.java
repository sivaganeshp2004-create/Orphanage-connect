package com.orphanageconnect.repository;

import com.orphanageconnect.entity.OrphanageRequest;
import com.orphanageconnect.entity.User;
import com.orphanageconnect.enums.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrphanageRequestRepository extends JpaRepository<OrphanageRequest, Long> {

    List<OrphanageRequest> findBySubmittedByOrderBySubmittedAtDesc(User user);

    List<OrphanageRequest> findByStatusOrderBySubmittedAtDesc(RequestStatus status);

    List<OrphanageRequest> findAllByOrderBySubmittedAtDesc();

    long countByStatus(RequestStatus status);
}
