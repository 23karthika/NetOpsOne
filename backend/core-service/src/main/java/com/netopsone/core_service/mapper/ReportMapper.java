package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.ReportResponse;
import com.netopsone.core_service.model.Report;
import org.springframework.stereotype.Component;

@Component
public class ReportMapper {
    public ReportResponse toResponse(Report report) {
        if (report == null) return null;
        return ReportResponse.builder()
                .reportId(report.getReportId())
                .type(report.getType().name())
                .parametersJson(report.getParametersJson())
                .generatedBy(report.getGeneratedById())
                .generatedAt(report.getGeneratedAt())
                .reportUri(report.getReportUri())
                .build();
    }
}
