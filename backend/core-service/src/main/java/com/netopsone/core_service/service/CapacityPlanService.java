package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.response.CapacityApprovalResponse;
import com.netopsone.core_service.dto.response.CapacityPlanResponse;
import com.netopsone.core_service.model.CapacityApproval;
import java.util.List;

public interface CapacityPlanService {
    CapacityPlanResponse submitPlan(Long siteId, Long interfaceId, Double currentCapacity,
            Double proposedCapacity, String reason, Long requestedById);
    List<CapacityPlanResponse> listPlans(String status);
    CapacityApprovalResponse approvePlan(Long planId, Long approvedById,
            CapacityApproval.ApprovalStatus decision, String comments);
}
