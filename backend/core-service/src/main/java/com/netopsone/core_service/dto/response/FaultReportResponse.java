package com.netopsone.core_service.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder
public class FaultReportResponse {
    private Long faultId;
    private Long reportedById;
    private Long siteId;
    private String siteName;
    private Long nodeId;
    private String nodeHostname;
    private Long interfaceId;
    private String interfaceName;
    private String severity;
    private String description;
    private String status;
    private LocalDateTime reportedAt;
}