package com.netopsone.core_service.dto.response;

import lombok.*;

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class HealthCheckResponse {
    private Long checkId;
    private String name;
    private String description;
    private String targetType;
    private Long targetId;          // ← added so frontend can send it back on Run
    private String conditionText;
    private Integer createdBy;
    private Boolean active;
}