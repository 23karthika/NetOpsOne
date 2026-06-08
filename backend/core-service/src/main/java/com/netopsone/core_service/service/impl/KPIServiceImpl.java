package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.dto.request.KPIRequest;
import com.netopsone.core_service.dto.response.KPIResponse;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.KPIMapper;
import com.netopsone.core_service.model.KPI;
import com.netopsone.core_service.repository.KPIRepository;
import com.netopsone.core_service.service.KPIService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KPIServiceImpl implements KPIService {

    private final KPIRepository kpiRepository;
    private final KPIMapper kpiMapper;

    @Override
    @Transactional
    public KPIResponse createKPI(KPIRequest request) {
        KPI kpi = KPI.builder()
                .name(request.getName())
                .definition(request.getDefinition())
                .targetValue(request.getTargetValue())
                .currentValue(request.getCurrentValue())
                .reportingPeriod(request.getReportingPeriod())
                .build();

        return kpiMapper.toResponse(kpiRepository.save(kpi));
    }

    @Override
    public List<KPIResponse> getAllKPIs() {
        return kpiRepository.findAll().stream()
                .map(kpiMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public KPIResponse getKPIById(Long kpiId) {
        KPI kpi = kpiRepository.findById(kpiId)
                .orElseThrow(() -> new ResourceNotFoundException("KPI not found with id: " + kpiId));
        return kpiMapper.toResponse(kpi);
    }

    @Override
    @Transactional
    public KPIResponse updateKPI(Long kpiId, KPIRequest request) {
        KPI kpi = kpiRepository.findById(kpiId)
                .orElseThrow(() -> new ResourceNotFoundException("KPI not found with id: " + kpiId));

        if (request.getName() != null) kpi.setName(request.getName());
        if (request.getDefinition() != null) kpi.setDefinition(request.getDefinition());
        if (request.getTargetValue() != null) kpi.setTargetValue(request.getTargetValue());
        if (request.getCurrentValue() != null) kpi.setCurrentValue(request.getCurrentValue());
        if (request.getReportingPeriod() != null) kpi.setReportingPeriod(request.getReportingPeriod());

        return kpiMapper.toResponse(kpiRepository.save(kpi));
    }
}
