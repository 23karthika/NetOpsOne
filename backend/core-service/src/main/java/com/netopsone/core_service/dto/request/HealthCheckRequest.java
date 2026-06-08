package com.netopsone.core_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class HealthCheckRequest {
    @NotBlank(message = "Name is required")
    private String name;
    private String description;
    @NotBlank(message = "Target type is required")
    private String targetType;
    private Long targetId;
    @NotBlank(message = "Condition text is required")
    private String conditionText;
    private Integer createdBy; // ← removed @NotNull; only populated on create, not update
    @NotNull(message = "Active flag is required")
    private Boolean active;
}