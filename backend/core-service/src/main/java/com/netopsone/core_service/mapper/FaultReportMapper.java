package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.FaultReportResponse;
import com.netopsone.core_service.model.FaultReport;
import org.springframework.stereotype.Component;

@Component
public class FaultReportMapper {
    public FaultReportResponse toResponse(FaultReport report) {
        if (report == null) return null;
        return FaultReportResponse.builder()
                .faultId(report.getFaultId())
                .reportedById(report.getReportedById())
                .siteId(report.getSite() != null ? report.getSite().getSiteId() : null)
                .siteName(report.getSite() != null ? report.getSite().getName() : null)
                .nodeId(report.getNode() != null ? report.getNode().getNodeId() : null)
                .nodeHostname(report.getNode() != null ? report.getNode().getHostname() : null)
                .interfaceId(report.getIface() != null ? report.getIface().getInterfaceId() : null)
                .interfaceName(report.getIface() != null ? report.getIface().getName() : null)
                .severity(report.getSeverity().name())
                .description(report.getDescription())
                .status(report.getStatus().name())
                .reportedAt(report.getReportedAt())
                .build();
    }
}