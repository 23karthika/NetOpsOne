package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.request.ReportRequest;
import com.netopsone.core_service.dto.response.ReportResponse;
import java.util.List;

public interface ReportService {
    ReportResponse generateReport(ReportRequest request);
    List<ReportResponse> getAllReports();
    List<ReportResponse> getReportsByType(String type);
    ReportResponse getReportById(Long reportId);
}
