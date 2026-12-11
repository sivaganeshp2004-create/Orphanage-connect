package com.orphanageconnect.service;

import com.orphanageconnect.dto.DistrictSummaryDto;
import com.orphanageconnect.entity.Orphanage;

import java.util.List;
import java.util.Optional;

public interface OrphanageService {

    List<Orphanage> getAllApprovedOrphanages();

    List<Orphanage> getApprovedOrphanagesByDistrict(String district);

    List<Orphanage> searchOrphanages(String district, String keyword);

    Optional<Orphanage> getOrphanageById(Long id);

    Optional<Orphanage> getOrphanageByIdAdmin(Long id);

    Orphanage saveOrphanage(Orphanage orphanage);

    void deleteOrphanage(Long id);

    List<Orphanage> getFeaturedOrphanages();

    List<DistrictSummaryDto> getDistrictSummaries();

    long countTotalApprovedOrphanages();
}
