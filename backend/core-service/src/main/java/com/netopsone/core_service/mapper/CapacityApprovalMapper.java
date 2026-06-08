package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.CapacityApprovalResponse;
import com.netopsone.core_service.model.CapacityApproval;
import org.springframework.stereotype.Component;

@Component
public class CapacityApprovalMapper {
    public CapacityApprovalResponse toResponse(CapacityApproval approval) {
        return CapacityApprovalResponse.builder()
                .approvalId(approval.getApprovalId())
                .planId(approval.getPlan().getPlanId())
                .approvedBy(approval.getApprovedById())
                .approvedAt(approval.getApprovedAt())
                .comments(approval.getComments())
                .status(approval.getStatus().name())
                .build();
    }
}
