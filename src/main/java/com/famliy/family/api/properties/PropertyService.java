package com.famliy.family.api.properties;

import com.famliy.family.api.common.dto.PropertyDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface PropertyService {
    PropertyDTO createProperty(PropertyDTO propertyDTO);
    PropertyDTO getPropertyById(UUID id);
    Page<PropertyDTO> getAllProperties(Pageable pageable);
    Page<PropertyDTO> getPropertiesByMemberId(UUID memberId, Pageable pageable);
    Page<PropertyDTO> getPropertiesByFilters(UUID memberId, String status, String location, Pageable pageable);
    PropertyDTO updateProperty(UUID id, PropertyDTO propertyDTO);
    void deleteProperty(UUID id);
}