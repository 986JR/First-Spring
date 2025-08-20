package com.famliy.family.api.properties;

import com.famliy.family.api.common.dto.PropertyDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/properties")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Property", description = "Property Management API")
public class PropertyController {

    private final PropertyService propertyService;

    @PostMapping
    @Operation(summary = "Create a new property", description = "Creates a new property with the provided details")
    @ApiResponse(responseCode = "201", description = "Property created successfully", 
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = PropertyDTO.class)))
    public ResponseEntity<PropertyDTO> createProperty(@Valid @RequestBody PropertyDTO propertyDTO) {
        log.info("REST request to create property: {}", propertyDTO.getTitle());
        PropertyDTO createdProperty = propertyService.createProperty(propertyDTO);
        return new ResponseEntity<>(createdProperty, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get property by ID", description = "Retrieves a property by their unique identifier")
    @ApiResponse(responseCode = "200", description = "Property retrieved successfully", 
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = PropertyDTO.class)))
    @ApiResponse(responseCode = "404", description = "Property not found")
    public ResponseEntity<PropertyDTO> getPropertyById(@PathVariable UUID id) {
        log.info("REST request to get property by ID: {}", id);
        PropertyDTO property = propertyService.getPropertyById(id);
        return ResponseEntity.ok(property);
    }

    @GetMapping
    @Operation(summary = "Get all properties", description = "Retrieves all properties with pagination, sorting and filtering")
    @ApiResponse(responseCode = "200", description = "Properties retrieved successfully", 
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = Page.class)))
    public ResponseEntity<Page<PropertyDTO>> getAllProperties(
            @Parameter(description = "Member ID to filter by") @RequestParam(required = false) UUID memberId,
            @Parameter(description = "Status to filter by") @RequestParam(required = false) String status,
            @Parameter(description = "Location to filter by") @RequestParam(required = false) String location,
            @Parameter(description = "Page number (0-indexed)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size") @RequestParam(defaultValue = "10") int size,
            @Parameter(description = "Sort by field") @RequestParam(defaultValue = "createdAt") String sortBy,
            @Parameter(description = "Sort direction (asc/desc)") @RequestParam(defaultValue = "desc") String sortDir) {
        
        log.info("REST request to get all properties with filters - page: {}, size: {}", page, size);
        
        Sort sort = sortDir.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<PropertyDTO> properties;
        if (memberId != null || status != null || location != null) {
            properties = propertyService.getPropertiesByFilters(memberId, status, location, pageable);
        } else {
            properties = propertyService.getAllProperties(pageable);
        }
        
        return ResponseEntity.ok(properties);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update property", description = "Updates an existing property with the provided details")
    @ApiResponse(responseCode = "200", description = "Property updated successfully", 
                 content = @Content(mediaType = "application/json", schema = @Schema(implementation = PropertyDTO.class)))
    @ApiResponse(responseCode = "404", description = "Property not found")
    public ResponseEntity<PropertyDTO> updateProperty(@PathVariable UUID id, @Valid @RequestBody PropertyDTO propertyDTO) {
        log.info("REST request to update property with ID: {}", id);
        PropertyDTO updatedProperty = propertyService.updateProperty(id, propertyDTO);
        return ResponseEntity.ok(updatedProperty);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete property", description = "Deletes a property by their unique identifier")
    @ApiResponse(responseCode = "204", description = "Property deleted successfully")
    @ApiResponse(responseCode = "404", description = "Property not found")
    public ResponseEntity<Void> deleteProperty(@PathVariable UUID id) {
        log.info("REST request to delete property with ID: {}", id);
        propertyService.deleteProperty(id);
        return ResponseEntity.noContent().build();
    }
}