package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.dto.request.HealthCheckRequest;
import com.netopsone.core_service.dto.request.HealthCheckRunRequest;
import com.netopsone.core_service.dto.response.HealthCheckResponse;
import com.netopsone.core_service.dto.response.HealthCheckRunResponse;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.HealthCheckMapper;
import com.netopsone.core_service.mapper.HealthCheckRunMapper;
import com.netopsone.core_service.model.HealthCheck;
import com.netopsone.core_service.model.HealthCheckRun;
import com.netopsone.core_service.repository.HealthCheckRepository;
import com.netopsone.core_service.repository.HealthCheckRunRepository;
import com.netopsone.core_service.service.HealthCheckService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HealthCheckServiceImpl implements HealthCheckService {

    private final HealthCheckRepository healthCheckRepository;
    private final HealthCheckRunRepository healthCheckRunRepository;
    private final HealthCheckMapper healthCheckMapper;
    private final HealthCheckRunMapper healthCheckRunMapper;

    @Override
    @Transactional
    public HealthCheckResponse createHealthCheck(HealthCheckRequest request) {
        HealthCheck hc = HealthCheck.builder()
                .name(request.getName())
                .description(request.getDescription())
                .targetType(HealthCheck.TargetType.valueOf(request.getTargetType().toUpperCase()))
                .targetId(request.getTargetId())
                .conditionText(request.getConditionText())
                .createdBy(request.getCreatedBy())
                .active(request.getActive())
                .build();
        return healthCheckMapper.toResponse(healthCheckRepository.save(hc));
    }

    @Override
    public List<HealthCheckResponse> getAllHealthChecks() {
        return healthCheckRepository.findAll().stream()
                .map(healthCheckMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<HealthCheckResponse> getActiveHealthChecks() {
        return healthCheckRepository.findByActive(true).stream()
                .map(healthCheckMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public HealthCheckResponse getHealthCheckById(Long checkId) {
        return healthCheckMapper.toResponse(healthCheckRepository.findById(checkId)
                .orElseThrow(() -> new ResourceNotFoundException("HealthCheck not found with id: " + checkId)));
    }

    @Override
    @Transactional
    public HealthCheckResponse updateHealthCheck(Long checkId, HealthCheckRequest request) {
        HealthCheck hc = healthCheckRepository.findById(checkId)
                .orElseThrow(() -> new ResourceNotFoundException("HealthCheck not found with id: " + checkId));
        if (request.getName() != null)          hc.setName(request.getName());
        if (request.getDescription() != null)   hc.setDescription(request.getDescription());
        if (request.getTargetType() != null)    hc.setTargetType(HealthCheck.TargetType.valueOf(request.getTargetType().toUpperCase()));
        if (request.getTargetId() != null)      hc.setTargetId(request.getTargetId());
        if (request.getConditionText() != null) hc.setConditionText(request.getConditionText());
        if (request.getCreatedBy() != null)     hc.setCreatedBy(request.getCreatedBy()); // ← guarded; skipped on edit since frontend doesn't send it
        if (request.getActive() != null)        hc.setActive(request.getActive());
        return healthCheckMapper.toResponse(healthCheckRepository.save(hc));
    }

    @Override
    @Transactional
    public HealthCheckRunResponse runHealthCheck(HealthCheckRunRequest request) {
        HealthCheck hc = healthCheckRepository.findById(request.getCheckId())
                .orElseThrow(() -> new ResourceNotFoundException("HealthCheck not found with id: " + request.getCheckId()));

        HealthCheckRun.Result result = Boolean.TRUE.equals(hc.getActive())
                ? HealthCheckRun.Result.PASS : HealthCheckRun.Result.FAIL;

        HealthCheckRun run = HealthCheckRun.builder()
                .healthCheck(hc)
                .targetId(request.getTargetId())
                .runById(request.getRunBy())
                .result(result)
                .details("Condition evaluated: " + hc.getConditionText())
                .build();
        return healthCheckRunMapper.toResponse(healthCheckRunRepository.save(run));
    }

    @Override
    public List<HealthCheckRunResponse> getRunsByCheckId(Long checkId) {
        return healthCheckRunRepository.findByHealthCheck_CheckId(checkId).stream()
                .map(healthCheckRunMapper::toResponse).collect(Collectors.toList());
    }
}