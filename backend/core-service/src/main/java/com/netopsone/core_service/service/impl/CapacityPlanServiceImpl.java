package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.dto.response.CapacityApprovalResponse;
import com.netopsone.core_service.dto.response.CapacityPlanResponse;
import com.netopsone.core_service.exception.BadRequestException;
import com.netopsone.core_service.exception.ConflictException;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.CapacityApprovalMapper;
import com.netopsone.core_service.mapper.CapacityPlanMapper;
import com.netopsone.core_service.model.*;
import com.netopsone.core_service.repository.*;
import com.netopsone.core_service.service.AuditLogService;
import com.netopsone.core_service.service.CapacityPlanService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@SuppressWarnings("null")
public class CapacityPlanServiceImpl implements CapacityPlanService {

    private final CapacityPlanRepository planRepository;
    private final CapacityApprovalRepository approvalRepository;
    private final SiteRepository siteRepository;
    private final InterfaceRepository interfaceRepository;
    private final AuditLogService auditLogService;
    private final CapacityPlanMapper planMapper;
    private final CapacityApprovalMapper approvalMapper;

    @Override
    @Transactional
    public CapacityPlanResponse submitPlan(Long siteId, Long interfaceId, Double currentCapacity,
            Double proposedCapacity, String reason, Long requestedById) {
        Site site = siteRepository.findById(siteId)
                .orElseThrow(() -> new ResourceNotFoundException("Site not found."));
        Interface iface = interfaceRepository.findById(interfaceId)
                .orElseThrow(() -> new ResourceNotFoundException("Interface not found."));

        CapacityPlan plan = CapacityPlan.builder()
                .site(site).iface(iface)
                .currentCapacity(currentCapacity)
                .proposedCapacity(proposedCapacity)
                .reason(reason)
                .requestedById(requestedById)
                .status(CapacityPlan.PlanStatus.PENDING)
                .build();

        CapacityPlan saved = planRepository.save(plan);
        auditLogService.logAction(requestedById, "SUBMIT_CAPACITY_PLAN",
                "CapacityPlan", saved.getPlanId(),
                "Proposed: " + proposedCapacity + " Mbps. Reason: " + reason);
        return planMapper.toResponse(saved);
    }

    @Override
    public List<CapacityPlanResponse> listPlans(String status) {
        List<CapacityPlan> plans;
        if (status != null && !status.isBlank()) {
            try {
                CapacityPlan.PlanStatus planStatus = CapacityPlan.PlanStatus.valueOf(status.toUpperCase());
                plans = planRepository.findByStatus(planStatus);
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Invalid status. Must be DRAFT, PENDING, APPROVED, REJECTED, or IMPLEMENTED.");
            }
        } else {
            plans = planRepository.findAll();
        }
        return plans.stream().map(planMapper::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public CapacityApprovalResponse approvePlan(Long planId, Long approvedById,
            CapacityApproval.ApprovalStatus decision, String comments) {
        CapacityPlan plan = planRepository.findById(planId)
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found."));

        if (plan.getStatus() != CapacityPlan.PlanStatus.PENDING) {
            throw new ConflictException("Only PENDING plans can be approved or rejected.");
        }

        CapacityApproval approval = CapacityApproval.builder()
                .plan(plan)
                .approvedById(approvedById)
                .comments(comments)
                .status(decision)
                .build();

        CapacityApproval saved = approvalRepository.save(approval);

        plan.setStatus(decision == CapacityApproval.ApprovalStatus.APPROVED
                ? CapacityPlan.PlanStatus.APPROVED : CapacityPlan.PlanStatus.REJECTED);
        planRepository.save(plan);

        auditLogService.logAction(approvedById, decision + "_CAPACITY_PLAN", "CapacityPlan", planId, comments);
        return approvalMapper.toResponse(saved);
    }
}
