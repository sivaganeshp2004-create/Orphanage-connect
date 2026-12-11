package com.orphanageconnect.service.impl;

import com.orphanageconnect.dto.DistrictSummaryDto;
import com.orphanageconnect.entity.Orphanage;
import com.orphanageconnect.enums.TamilNaduDistrict;
import com.orphanageconnect.repository.OrphanageRepository;
import com.orphanageconnect.service.OrphanageService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class OrphanageServiceImpl implements OrphanageService {

    private final OrphanageRepository orphanageRepository;

    public OrphanageServiceImpl(OrphanageRepository orphanageRepository) {
        this.orphanageRepository = orphanageRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orphanage> getAllApprovedOrphanages() {
        return orphanageRepository.findByApprovedTrueOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orphanage> getApprovedOrphanagesByDistrict(String district) {
        if (district == null || district.trim().isEmpty()) {
            return getAllApprovedOrphanages();
        }
        return orphanageRepository.findByDistrictIgnoreCaseAndApprovedTrue(district.trim());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orphanage> searchOrphanages(String district, String keyword) {
        String cleanDistrict = (district != null && !district.trim().isEmpty()) ? district.trim() : null;
        String cleanKeyword = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;

        if (cleanDistrict == null && cleanKeyword == null) {
            return getAllApprovedOrphanages();
        }

        return orphanageRepository.searchOrphanages(cleanDistrict, cleanKeyword);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Orphanage> getOrphanageById(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return orphanageRepository.findByIdAndApprovedTrue(id);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Orphanage> getOrphanageByIdAdmin(Long id) {
        if (id == null) {
            return Optional.empty();
        }
        return orphanageRepository.findById(id);
    }

    @Override
    public Orphanage saveOrphanage(Orphanage orphanage) {
        return orphanageRepository.save(orphanage);
    }

    @Override
    public void deleteOrphanage(Long id) {
        orphanageRepository.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Orphanage> getFeaturedOrphanages() {
        return orphanageRepository.findTop6ByApprovedTrueOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DistrictSummaryDto> getDistrictSummaries() {
        List<DistrictSummaryDto> summaries = new ArrayList<>();
        for (TamilNaduDistrict district : TamilNaduDistrict.getAllDistricts()) {
            long count = orphanageRepository.countByDistrictIgnoreCaseAndApprovedTrue(district.name());
            // also check display name if stored that way
            if (count == 0) {
                count = orphanageRepository.countByDistrictIgnoreCaseAndApprovedTrue(district.getDisplayName());
            }
            summaries.add(new DistrictSummaryDto(district.name(), district.getDisplayName(), count));
        }
        return summaries;
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalApprovedOrphanages() {
        return orphanageRepository.countByApprovedTrue();
    }
}
