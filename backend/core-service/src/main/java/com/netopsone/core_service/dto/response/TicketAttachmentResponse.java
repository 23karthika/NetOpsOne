package com.netopsone.core_service.dto.response;

import lombok.*;
import java.time.LocalDateTime;

@Data @Builder
public class TicketAttachmentResponse {
    private Long attachmentId;
    private String fileUri;
    private String description;
    private Long uploadedById;
    private LocalDateTime uploadedAt;
}
