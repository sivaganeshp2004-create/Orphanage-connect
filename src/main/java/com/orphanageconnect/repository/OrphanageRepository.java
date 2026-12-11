package com.orphanageconnect.repository;

import com.orphanageconnect.entity.Orphanage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrphanageRepository extends JpaRepository<Orphanage, Long> {

    List<Orphanage> findByApprovedTrueOrderByCreatedAtDesc();

    List<Orphanage> findByDistrictIgnoreCaseAndApprovedTrue(String district);

    Optional<Orphanage> findByIdAndApprovedTrue(Long id);

    long countByApprovedTrue();

    long countByDistrictIgnoreCaseAndApprovedTrue(String district);

    @Query("SELECT o FROM Orphanage o WHERE o.approved = true " +
           "AND (:district IS NULL OR :district = '' OR LOWER(o.district) = LOWER(:district)) " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(o.orphanageName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(o.address) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(o.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY o.createdAt DESC")
    List<Orphanage> searchOrphanages(@Param("district") String district, @Param("keyword") String keyword);

    List<Orphanage> findTop6ByApprovedTrueOrderByCreatedAtDesc();
}
