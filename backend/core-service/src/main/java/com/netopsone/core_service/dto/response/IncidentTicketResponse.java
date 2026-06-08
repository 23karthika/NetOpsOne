package com.netopsone.core_service.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder
public class IncidentTicketResponse {
    private Long ticketId;
    private Long faultId;
    private String faultDescription;
    private String faultSiteName;
    private Long createdById;
    private String createdByName;
    private Long assignedToId;
    private String assignedToName;
    private String priority;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime resolvedAt;
    private String resolutionNotes;
    // SLA fields
    private LocalDateTime slaResponseDueAt;
    private LocalDateTime slaResolutionDueAt;
    private Boolean slaBreached;
}