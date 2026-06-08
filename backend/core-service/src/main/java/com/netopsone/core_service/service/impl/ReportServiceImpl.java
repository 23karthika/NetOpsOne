package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.dto.request.ReportRequest;
import com.netopsone.core_service.dto.response.ReportResponse;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.ReportMapper;
import com.netopsone.core_service.model.Report;
import com.netopsone.core_service.repository.ReportRepository;
import com.netopsone.core_service.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;
    private final ReportMapper reportMapper;

    @Override
    @Transactional
    public ReportResponse generateReport(ReportRequest request) {
        Report report = Report.builder()
                .type(Report.ReportType.valueOf(request.getType().toUpperCase()))
                .parametersJson(request.getParametersJson())
                .generatedById(request.getGeneratedBy())
                .reportUri(request.getReportUri())
                .build();
        return reportMapper.toResponse(reportRepository.save(report));
    }

    @Override
    public List<ReportResponse> getAllReports() {
        return reportRepository.findAll().stream()
                .map(reportMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public List<ReportResponse> getReportsByType(String type) {
        return reportRepository.findByType(Report.ReportType.valueOf(type.toUpperCase())).stream()
                .map(reportMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    public ReportResponse getReportById(Long reportId) {
        return reportMapper.toResponse(reportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Report not found with id: " + reportId)));
    }
}
