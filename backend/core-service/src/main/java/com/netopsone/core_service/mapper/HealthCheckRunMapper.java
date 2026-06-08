package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.HealthCheckRunResponse;
import com.netopsone.core_service.model.HealthCheckRun;
import org.springframework.stereotype.Component;

@Component
public class HealthCheckRunMapper {
    public HealthCheckRunResponse toResponse(HealthCheckRun run) {
        if (run == null) return null;
        return HealthCheckRunResponse.builder()
                .runId(run.getRunId())
                .checkId(run.getHealthCheck().getCheckId())
                .checkName(run.getHealthCheck().getName())
                .targetId(run.getTargetId())
                .runBy(run.getRunById())
                .runAt(run.getRunAt())
                .result(run.getResult().name())
                .details(run.getDetails())
                .build();
    }
}
