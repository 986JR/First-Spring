package com.famliy.family.api.common.dto;

import com.famliy.family.api.properties.Property;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PropertyDTO {

    private UUID id;

    @NotNull(message = "Member ID is required")
    private UUID memberId;

    @NotBlank(message = "Title is required")
    private String title;

    private String description;
    private String location;

    @NotNull(message = "Status is required")
    private Property.PropertyStatus status;

    private BigDecimal estimatedValue;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long version;
}