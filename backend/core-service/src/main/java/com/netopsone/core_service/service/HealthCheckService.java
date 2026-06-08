package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.request.HealthCheckRequest;
import com.netopsone.core_service.dto.request.HealthCheckRunRequest;
import com.netopsone.core_service.dto.response.HealthCheckResponse;
import com.netopsone.core_service.dto.response.HealthCheckRunResponse;
import java.util.List;

public interface HealthCheckService {

    HealthCheckResponse createHealthCheck(HealthCheckRequest request);

    List<HealthCheckResponse> getAllHealthChecks();

    List<HealthCheckResponse> getActiveHealthChecks();

    HealthCheckResponse getHealthCheckById(Long checkId);

    HealthCheckResponse updateHealthCheck(Long checkId, HealthCheckRequest request);

    HealthCheckRunResponse runHealthCheck(HealthCheckRunRequest request);
    
    List<HealthCheckRunResponse> getRunsByCheckId(Long checkId);
}
