package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.CapacityPlanResponse;
import com.netopsone.core_service.model.CapacityPlan;
import org.springframework.stereotype.Component;

@Component
public class CapacityPlanMapper {
    public CapacityPlanResponse toResponse(CapacityPlan plan) {
        return CapacityPlanResponse.builder()
                .planId(plan.getPlanId())
                .siteId(plan.getSite() != null ? plan.getSite().getSiteId() : null)
                .siteName(plan.getSite() != null ? plan.getSite().getName() : null)
                .siteCode(plan.getSite() != null ? plan.getSite().getSiteCode() : null)
                .interfaceId(plan.getIface() != null ? plan.getIface().getInterfaceId() : null)
                .interfaceName(plan.getIface() != null ? plan.getIface().getName() : null)
                .currentCapacity(plan.getCurrentCapacity())
                .proposedCapacity(plan.getProposedCapacity())
                .reason(plan.getReason())
                .requestedBy(plan.getRequestedById())
                .requestedAt(plan.getRequestedAt())
                .status(plan.getStatus().name())
                .build();
    }
}