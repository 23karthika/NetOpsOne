package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.HealthCheckResponse;
import com.netopsone.core_service.model.HealthCheck;
import org.springframework.stereotype.Component;

@Component
public class HealthCheckMapper {
    public HealthCheckResponse toResponse(HealthCheck hc) {
        if (hc == null) return null;
        return HealthCheckResponse.builder()
                .checkId(hc.getCheckId())
                .name(hc.getName())
                .description(hc.getDescription())
                .targetType(hc.getTargetType().name())
                .targetId(hc.getTargetId())             // ← added
                .conditionText(hc.getConditionText())
                .createdBy(hc.getCreatedBy())
                .active(hc.getActive())
                .build();
    }
}