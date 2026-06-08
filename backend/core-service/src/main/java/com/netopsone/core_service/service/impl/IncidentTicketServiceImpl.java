package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.aspect.Auditable;
import com.netopsone.core_service.dto.request.IncidentTicketRequest;
import com.netopsone.core_service.dto.request.NotificationRequest;
import com.netopsone.core_service.dto.request.TicketAttachmentRequest;
import com.netopsone.core_service.dto.response.IncidentTicketResponse;
import com.netopsone.core_service.dto.response.SLARecordResponse;
import com.netopsone.core_service.dto.response.TicketAttachmentResponse;
import com.netopsone.core_service.exception.IncidentNotFoundException;
import com.netopsone.core_service.exception.InvalidTicketStateException;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.IncidentTicketMapper;
import com.netopsone.core_service.model.*;
import com.netopsone.core_service.repository.*;
import com.netopsone.core_service.service.IncidentTicketService;
import com.netopsone.core_service.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IncidentTicketServiceImpl implements IncidentTicketService {

    private final IncidentTicketRepository ticketRepository;
    private final FaultReportRepository faultRepository;
    private final SLARecordRepository slaRepository;
    private final TicketAttachmentRepository attachmentRepository;
    private final IncidentTicketMapper mapper;
    private final NotificationService notificationService;

    @Override
    @Transactional
    @Auditable(action = "CREATE_TICKET", resourceType = "IncidentTicket")
    public IncidentTicketResponse createTicket(IncidentTicketRequest request) {
        FaultReport fault = faultRepository.findById(request.getFaultId())
                .orElseThrow(() -> new ResourceNotFoundException("Fault not found"));

        IncidentTicket ticket = IncidentTicket.builder()
                .fault(fault)
                .createdById(request.getCreatedById())
                .assignedToId(request.getAssignedToId())
                .priority(IncidentTicket.Priority.valueOf(request.getPriority().toUpperCase()))
                .status(IncidentTicket.Status.OPEN)
                .build();

        IncidentTicket savedTicket = ticketRepository.save(ticket);

        int resHours = request.getPriority().equalsIgnoreCase("P1") ? 4 : 24;
        SLARecord sla = SLARecord.builder()
                .ticket(savedTicket)
                .responseDueAt(LocalDateTime.now().plusHours(1))
                .resolutionDueAt(LocalDateTime.now().plusHours(resHours))
                .build();
        slaRepository.save(sla);

        // Notify assigned engineer
        if (request.getAssignedToId() != null) {
            sendNotification(
                request.getAssignedToId().intValue(),
                savedTicket.getTicketId(),
                "You have been assigned ticket #" + savedTicket.getTicketId()
                    + " (Priority: " + request.getPriority() + ") for fault #"
                    + fault.getFaultId() + ": " + fault.getDescription(),
                "TICKET"
            );
        }

        // Notify the fault reporter
        if (fault.getReportedById() != null &&
                !fault.getReportedById().equals(request.getCreatedById())) {
            sendNotification(
                fault.getReportedById().intValue(),
                savedTicket.getTicketId(),
                "Your fault report #" + fault.getFaultId()
                    + " has been escalated to ticket #" + savedTicket.getTicketId()
                    + " with priority " + request.getPriority(),
                "TICKET"
            );
        }

        return mapper.toTicketResponse(savedTicket);
    }

    @Override
    public List<IncidentTicketResponse> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(mapper::toTicketResponse).collect(Collectors.toList());
    }

    @Override
    public IncidentTicketResponse getTicketById(Long ticketId) {
        return mapper.toTicketResponse(ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IncidentNotFoundException(
                    "Ticket not found with ID: " + ticketId)));
    }

    @Override
    @Transactional
    public IncidentTicketResponse updateTicketStatus(Long ticketId, String status, String notes) {
        IncidentTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IncidentNotFoundException(
                    "Ticket not found with ID: " + ticketId));

        IncidentTicket.Status newStatus;
        try {
            newStatus = IncidentTicket.Status.valueOf(status.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new InvalidTicketStateException(
                "Invalid status. Accepted: OPEN, IN_PROGRESS, PENDING, RESOLVED, CLOSED");
        }

        if (ticket.getStatus() == IncidentTicket.Status.CLOSED) {
            throw new InvalidTicketStateException("Cannot change the status of a CLOSED ticket.");
        }

        ticket.setStatus(newStatus);
        if (notes != null) ticket.setResolutionNotes(notes);
        if (newStatus == IncidentTicket.Status.RESOLVED ||
                newStatus == IncidentTicket.Status.CLOSED) {
            ticket.setResolvedAt(LocalDateTime.now());
        }

        IncidentTicket saved = ticketRepository.save(ticket);

        // Notify assigned engineer about status change
        if (saved.getAssignedToId() != null) {
            sendNotification(
                saved.getAssignedToId().intValue(),
                saved.getTicketId(),
                "Ticket #" + saved.getTicketId() + " status updated to " + newStatus.name(),
                "TICKET"
            );
        }

        // Notify fault reporter when ticket is resolved
        if (newStatus == IncidentTicket.Status.RESOLVED && saved.getFault() != null) {
            Long reporterId = saved.getFault().getReportedById();
            if (reporterId != null) {
                sendNotification(
                    reporterId.intValue(),
                    saved.getTicketId(),
                    "Your fault report #" + saved.getFault().getFaultId()
                        + " has been resolved. Ticket #" + saved.getTicketId()
                        + " is now " + newStatus.name(),
                    "TICKET"
                );
            }
        }

        return mapper.toTicketResponse(saved);
    }

    @Override
    @Transactional
    public IncidentTicketResponse assignTicket(Long ticketId, Long assignedToId) {
        IncidentTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IncidentNotFoundException(
                    "Ticket not found with ID: " + ticketId));
        ticket.setAssignedToId(assignedToId);
        IncidentTicket saved = ticketRepository.save(ticket);

        // Notify newly assigned engineer
        sendNotification(
            assignedToId.intValue(),
            ticketId,
            "You have been assigned to ticket #" + ticketId
                + " (Priority: " + ticket.getPriority().name() + ")",
            "TICKET"
        );

        return mapper.toTicketResponse(saved);
    }

    @Override
    @Transactional
    public TicketAttachmentResponse uploadAttachment(Long ticketId,
            TicketAttachmentRequest request) {
        IncidentTicket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IncidentNotFoundException(
                    "Ticket not found with ID: " + ticketId));

        TicketAttachment attachment = TicketAttachment.builder()
                .ticket(ticket)
                .fileUri(request.getFileUri())
                .checksum(request.getChecksum())
                .description(request.getDescription())
                .uploadedById(request.getUploadedById())
                .build();

        TicketAttachment saved = attachmentRepository.save(attachment);

        return TicketAttachmentResponse.builder()
                .attachmentId(saved.getAttachmentId())
                .fileUri(saved.getFileUri())
                .description(saved.getDescription())
                .uploadedById(saved.getUploadedById())
                .uploadedAt(saved.getUploadedAt())
                .build();
    }

    @Override
    public SLARecordResponse getSlaRecord(Long ticketId) {
        SLARecord sla = slaRepository.findByTicket_TicketId(ticketId)
                .orElseThrow(() -> new IncidentNotFoundException(
                    "SLA not found for Ticket ID: " + ticketId));
        return mapper.toSLAResponse(sla);
    }

    // ── Helper ────────────────────────────────────────────────────────
    private void sendNotification(Integer userId, Long entityId,
            String message, String category) {
        try {
            NotificationRequest req = new NotificationRequest();
            req.setUserId(userId);
            req.setEntityId(entityId);
            req.setMessage(message);
            req.setCategory(category);
            notificationService.createNotification(req);
        } catch (Exception e) {
            // Never let notification failure break the main transaction
        }
    }

    @Override
    public List<TicketAttachmentResponse> getAttachments(Long ticketId) {
        return attachmentRepository.findByTicket_TicketId(ticketId).stream()
            .map(a -> TicketAttachmentResponse.builder()
                .attachmentId(a.getAttachmentId())
                .fileUri(a.getFileUri())
                .description(a.getDescription())
                .uploadedById(a.getUploadedById())
                .uploadedAt(a.getUploadedAt())
                .build())
            .collect(Collectors.toList());
    }

    @Override
    public TicketAttachmentResponse getAttachment(Long ticketId, Long attachmentId) {
        TicketAttachment a = attachmentRepository.findById(attachmentId)
            .orElseThrow(() -> new ResourceNotFoundException("Attachment not found"));
        return TicketAttachmentResponse.builder()
            .attachmentId(a.getAttachmentId())
            .fileUri(a.getFileUri())
            .description(a.getDescription())
            .uploadedById(a.getUploadedById())
            .uploadedAt(a.getUploadedAt())
            .build();
    }
}