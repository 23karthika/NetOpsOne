package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.request.FaultReportRequest;
import com.netopsone.core_service.dto.response.FaultReportResponse;
import java.util.List;

public interface FaultReportService {
    FaultReportResponse createFaultReport(FaultReportRequest request);
    List<FaultReportResponse> getAllFaultReports();
    FaultReportResponse updateFaultStatus(Long faultId, String newStatus);
}
