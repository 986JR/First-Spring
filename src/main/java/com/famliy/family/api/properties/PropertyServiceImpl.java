package com.famliy.family.api.properties;

import com.famliy.family.api.common.dto.PropertyDTO;
import com.famliy.family.api.members.Member;
import com.famliy.family.api.members.MemberRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;
    private final MemberRepository memberRepository;

    @Override
    @Transactional
    public PropertyDTO createProperty(PropertyDTO propertyDTO) {
        log.info("Creating property with title: {}", propertyDTO.getTitle());
        
        // Check if member exists
        Member member = memberRepository.findById(propertyDTO.getMemberId())
                .orElseThrow(() -> new EntityNotFoundException("Member not found with ID: " + propertyDTO.getMemberId()));
        
        Property property = Property.builder()
                .member(member)
                .title(propertyDTO.getTitle())
                .description(propertyDTO.getDescription())
                .location(propertyDTO.getLocation())
                .status(propertyDTO.getStatus())
                .estimatedValue(propertyDTO.getEstimatedValue())
                .build();
                
        Property savedProperty = propertyRepository.save(property);
        log.info("Property created with ID: {}", savedProperty.getId());
        
        return mapToDTO(savedProperty);
    }

    @Override
    @Transactional(readOnly = true)
    public PropertyDTO getPropertyById(UUID id) {
        log.info("Fetching property with ID: {}", id);
        Property property = propertyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Property not found with ID: " + id));
        return mapToDTO(property);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PropertyDTO> getAllProperties(Pageable pageable) {
        log.info("Fetching all properties with pagination");
        return propertyRepository.findAll(pageable).map(this::mapToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PropertyDTO> getPropertiesByMemberId(UUID memberId, Pageable pageable) {
        log.info("Fetching properties for member ID: {}", memberId);
        return propertyRepository.findByMemberId(memberId, pageable).map(this::mapToDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PropertyDTO> getPropertiesByFilters(UUID memberId, String status, String location, Pageable pageable) {
        log.info("Fetching properties with filters - memberId: {}, status: {}, location: {}", memberId, status, location);
        
        Property.PropertyStatus propertyStatus = status != null ? Property.PropertyStatus.valueOf(status.toUpperCase()) : null;
        
        return propertyRepository.findByFilters(memberId, propertyStatus, location, pageable).map(this::mapToDTO);
    }

    @Override
    @Transactional
    public PropertyDTO updateProperty(UUID id, PropertyDTO propertyDTO) {
        log.info("Updating property with ID: {}", id);
        
        Property existingProperty = propertyRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Property not found with ID: " + id));
        
        // Check if member exists
        Member member = memberRepository.findById(propertyDTO.getMemberId())
                .orElseThrow(() -> new EntityNotFoundException("Member not found with ID: " + propertyDTO.getMemberId()));
        
        existingProperty.setMember(member);
        existingProperty.setTitle(propertyDTO.getTitle());
        existingProperty.setDescription(propertyDTO.getDescription());
        existingProperty.setLocation(propertyDTO.getLocation());
        existingProperty.setStatus(propertyDTO.getStatus());
        existingProperty.setEstimatedValue(propertyDTO.getEstimatedValue());
        
        Property updatedProperty = propertyRepository.save(existingProperty);
        log.info("Property updated with ID: {}", updatedProperty.getId());
        
        return mapToDTO(updatedProperty);
    }

    @Override
    @Transactional
    public void deleteProperty(UUID id) {
        log.info("Deleting property with ID: {}", id);
        if (!propertyRepository.existsById(id)) {
            throw new EntityNotFoundException("Property not found with ID: " + id);
        }
        propertyRepository.deleteById(id);
        log.info("Property deleted with ID: {}", id);
    }

    private PropertyDTO mapToDTO(Property property) {
        return PropertyDTO.builder()
                .id(property.getId())
                .memberId(property.getMember().getId())
                .title(property.getTitle())
                .description(property.getDescription())
                .location(property.getLocation())
                .status(property.getStatus())
                .estimatedValue(property.getEstimatedValue())
                .createdAt(property.getCreatedAt())
                .updatedAt(property.getUpdatedAt())
                .version(property.getVersion())
                .build();
    }
}