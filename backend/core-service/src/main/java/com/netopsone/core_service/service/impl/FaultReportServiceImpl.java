package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.aspect.Auditable;
import com.netopsone.core_service.dto.request.FaultReportRequest;
import com.netopsone.core_service.dto.response.FaultReportResponse;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.FaultReportMapper;
import com.netopsone.core_service.model.EdgeNode;
import com.netopsone.core_service.model.FaultReport;
import com.netopsone.core_service.model.Interface;
import com.netopsone.core_service.model.Site;
import com.netopsone.core_service.repository.EdgeNodeRepository;
import com.netopsone.core_service.repository.FaultReportRepository;
import com.netopsone.core_service.repository.InterfaceRepository;
import com.netopsone.core_service.repository.SiteRepository;
import com.netopsone.core_service.service.FaultReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FaultReportServiceImpl implements FaultReportService {

    private final FaultReportRepository faultReportRepository;
    private final SiteRepository siteRepository;
    private final EdgeNodeRepository edgeNodeRepository;
    private final InterfaceRepository interfaceRepository;
    private final FaultReportMapper mapper;

    @Override
    @Transactional
    @Auditable(action = "CREATE_FAULT", resourceType = "FaultReport")
    public FaultReportResponse createFaultReport(FaultReportRequest request) {
        Site site = siteRepository.findById(request.getSiteId())
                .orElseThrow(() -> new ResourceNotFoundException("Site not found"));

        EdgeNode node = null;
        if (request.getNodeId() != null) {
            node = edgeNodeRepository.findById(request.getNodeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Node not found"));
        }

        Interface iface = null;
        if (request.getInterfaceId() != null) {
            iface = interfaceRepository.findById(request.getInterfaceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Interface not found"));
        }

        FaultReport report = FaultReport.builder()
                .reportedById(request.getReportedById())
                .site(site)
                .node(node)
                .iface(iface)
                .severity(FaultReport.Severity.valueOf(request.getSeverity().toUpperCase()))
                .description(request.getDescription())
                .status(FaultReport.Status.OPEN)
                .build();

        return mapper.toResponse(faultReportRepository.save(report));
    }

    @Override
    public List<FaultReportResponse> getAllFaultReports() {
        return faultReportRepository.findAll().stream()
                .map(mapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public FaultReportResponse updateFaultStatus(Long faultId, String newStatus) {
        FaultReport report = faultReportRepository.findById(faultId)
                .orElseThrow(() -> new ResourceNotFoundException("Fault Report not found"));
        report.setStatus(FaultReport.Status.valueOf(newStatus.toUpperCase()));
        return mapper.toResponse(faultReportRepository.save(report));
    }
}