package com.netopsone.core_service.service;

import java.util.List;

import com.netopsone.core_service.dto.request.IncidentTicketRequest;
import com.netopsone.core_service.dto.request.TicketAttachmentRequest;
import com.netopsone.core_service.dto.response.IncidentTicketResponse;
import com.netopsone.core_service.dto.response.SLARecordResponse;
import com.netopsone.core_service.dto.response.TicketAttachmentResponse;

public interface IncidentTicketService {

    IncidentTicketResponse createTicket(IncidentTicketRequest request);

    List<IncidentTicketResponse> getAllTickets();

    IncidentTicketResponse getTicketById(Long ticketId);

    IncidentTicketResponse updateTicketStatus(Long ticketId, String status, String resolutionNotes);

    IncidentTicketResponse assignTicket(Long ticketId, Long assignedToId);

    TicketAttachmentResponse uploadAttachment(Long ticketId, TicketAttachmentRequest request);

    SLARecordResponse getSlaRecord(Long ticketId);

    List<TicketAttachmentResponse> getAttachments(Long ticketId);

    TicketAttachmentResponse getAttachment(Long ticketId, Long attachmentId);
    
}