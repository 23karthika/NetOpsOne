package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.KPIResponse;
import com.netopsone.core_service.model.KPI;
import org.springframework.stereotype.Component;

@Component
public class KPIMapper {

    public KPIResponse toResponse(KPI kpi) {
        if (kpi == null) return null;
        return KPIResponse.builder()
                .kpiId(kpi.getKpiId())
                .name(kpi.getName())
                .definition(kpi.getDefinition())
                .targetValue(kpi.getTargetValue())
                .currentValue(kpi.getCurrentValue())
                .reportingPeriod(kpi.getReportingPeriod())
                .build();
    }
}
