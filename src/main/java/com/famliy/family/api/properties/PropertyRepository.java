package com.famliy.family.api.properties;

import com.famliy.family.api.properties.Property;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PropertyRepository extends JpaRepository<Property, UUID>, JpaSpecificationExecutor<Property> {
    Page<Property> findByMemberId(UUID memberId, Pageable pageable);
    Page<Property> findByStatus(Property.PropertyStatus status, Pageable pageable);
    Page<Property> findByLocationContainingIgnoreCase(String location, Pageable pageable);
    
    @Query("SELECT p FROM Property p WHERE " +
           "(:memberId IS NULL OR p.member.id = :memberId) AND " +
           "(:status IS NULL OR p.status = :status) AND " +
           "(:location IS NULL OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%')))")
    Page<Property> findByFilters(@Param("memberId") UUID memberId, 
                                @Param("status") Property.PropertyStatus status, 
                                @Param("location") String location, 
                                Pageable pageable);
}