package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.request.KPIRequest;
import com.netopsone.core_service.dto.response.KPIResponse;
import java.util.List;

public interface KPIService {
    KPIResponse createKPI(KPIRequest request);
    List<KPIResponse> getAllKPIs();
    KPIResponse getKPIById(Long kpiId);
    KPIResponse updateKPI(Long kpiId, KPIRequest request);
}
