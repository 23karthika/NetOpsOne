package com.netopsone.core_service.mapper;

import com.netopsone.core_service.dto.response.IncidentTicketResponse;
import com.netopsone.core_service.dto.response.SLARecordResponse;
import com.netopsone.core_service.model.IncidentTicket;
import com.netopsone.core_service.model.SLARecord;
import org.springframework.stereotype.Component;

@Component
public class IncidentTicketMapper {

    public IncidentTicketResponse toTicketResponse(IncidentTicket ticket) {
        if (ticket == null) return null;

        IncidentTicketResponse.IncidentTicketResponseBuilder builder =
                IncidentTicketResponse.builder()
                        .ticketId(ticket.getTicketId())
                        .faultId(ticket.getFault() != null ? ticket.getFault().getFaultId() : null)
                        .faultDescription(ticket.getFault() != null ? ticket.getFault().getDescription() : null)
                        .faultSiteName(ticket.getFault() != null && ticket.getFault().getSite() != null
                                ? ticket.getFault().getSite().getName() : null)
                        .createdById(ticket.getCreatedById())
                        .assignedToId(ticket.getAssignedToId())
                        .priority(ticket.getPriority().name())
                        .status(ticket.getStatus().name())
                        .createdAt(ticket.getCreatedAt())
                        .resolvedAt(ticket.getResolvedAt())
                        .resolutionNotes(ticket.getResolutionNotes());

        // Include SLA if loaded
        if (ticket.getSlaRecord() != null) {
            SLARecord sla = ticket.getSlaRecord();
            builder.slaResponseDueAt(sla.getResponseDueAt())
                   .slaResolutionDueAt(sla.getResolutionDueAt())
                   .slaBreached(sla.getBreachFlag());
        }

        return builder.build();
    }

    public SLARecordResponse toSLAResponse(SLARecord sla) {
        if (sla == null) return null;
        return SLARecordResponse.builder()
                .slaId(sla.getSlaId())
                .ticketId(sla.getTicket().getTicketId())
                .responseDueAt(sla.getResponseDueAt())
                .resolutionDueAt(sla.getResolutionDueAt())
                .breachFlag(sla.getBreachFlag())
                .build();
    }
}