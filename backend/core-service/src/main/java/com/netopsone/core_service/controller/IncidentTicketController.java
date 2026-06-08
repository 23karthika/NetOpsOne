package com.netopsone.core_service.controller;

import com.netopsone.core_service.api.APIResponse;
import com.netopsone.core_service.dto.request.IncidentTicketRequest;
import com.netopsone.core_service.dto.request.TicketAttachmentRequest;
import com.netopsone.core_service.dto.response.IncidentTicketResponse;
import com.netopsone.core_service.dto.response.SLARecordResponse;
import com.netopsone.core_service.dto.response.TicketAttachmentResponse;
import com.netopsone.core_service.service.IncidentTicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/tickets")
@RequiredArgsConstructor
public class IncidentTicketController {

    private final IncidentTicketService service;

    private static final String UPLOAD_DIR = "uploads/tickets/";

    @PostMapping
    public ResponseEntity<APIResponse<IncidentTicketResponse>> createTicket(
            @Valid @RequestBody IncidentTicketRequest request) {
        return new ResponseEntity<>(
            new APIResponse<>("SUCCESS", "Ticket created", service.createTicket(request)),
            HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<APIResponse<List<IncidentTicketResponse>>> getAllTickets() {
        return ResponseEntity.ok(
            new APIResponse<>("SUCCESS", "Fetched tickets", service.getAllTickets()));
    }

    @GetMapping("/{ticketId}")
    public ResponseEntity<APIResponse<IncidentTicketResponse>> getTicketById(
            @PathVariable Long ticketId) {
        return ResponseEntity.ok(
            new APIResponse<>("SUCCESS", "Fetched ticket", service.getTicketById(ticketId)));
    }

    @PatchMapping("/{ticketId}")
    public ResponseEntity<APIResponse<IncidentTicketResponse>> updateTicketStatus(
            @PathVariable Long ticketId,
            @RequestParam String status,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(
            new APIResponse<>("SUCCESS", "Updated ticket",
                service.updateTicketStatus(ticketId, status, notes)));
    }

    @PatchMapping("/{ticketId}/assign")
    public ResponseEntity<APIResponse<IncidentTicketResponse>> assignTicket(
            @PathVariable Long ticketId,
            @RequestParam Long assignedToId) {
        return ResponseEntity.ok(
            new APIResponse<>("SUCCESS", "Ticket assigned",
                service.assignTicket(ticketId, assignedToId)));
    }

    @GetMapping("/{ticketId}/attachments")
    public ResponseEntity<APIResponse<List<TicketAttachmentResponse>>> getAttachments(
            @PathVariable Long ticketId) {
        return ResponseEntity.ok(
            new APIResponse<>("SUCCESS", "Fetched attachments",
                service.getAttachments(ticketId)));
    }

    @PostMapping("/{ticketId}/attachments/upload")
    public ResponseEntity<APIResponse<TicketAttachmentResponse>> uploadFile(
            @PathVariable Long ticketId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("uploadedById") Long uploadedBy,
            @RequestParam(value = "description", required = false) String description) {

        try {
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            String originalFilename = file.getOriginalFilename();
            String uniqueFilename = UUID.randomUUID() + "_" + originalFilename;
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            TicketAttachmentRequest req = new TicketAttachmentRequest();
            req.setFileUri(UPLOAD_DIR + uniqueFilename);
            req.setDescription(description);
            req.setUploadedById(uploadedBy);

            TicketAttachmentResponse saved = service.uploadAttachment(ticketId, req);
            return new ResponseEntity<>(
                new APIResponse<>("SUCCESS", "File uploaded", saved),
                HttpStatus.CREATED);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new APIResponse<>("ERROR", "File upload failed: " + e.getMessage(), null));
        }
    }

    @GetMapping("/{ticketId}/attachments/{attachmentId}/download")
    public ResponseEntity<Resource> downloadAttachment(
            @PathVariable Long ticketId,
            @PathVariable Long attachmentId) {
        try {
            TicketAttachmentResponse attachment = service.getAttachment(ticketId, attachmentId);
            Path filePath = Paths.get(attachment.getFileUri());
            Resource resource = new UrlResource(filePath.toUri());

            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            String contentType = Files.probeContentType(filePath);
            if (contentType == null) contentType = "application/octet-stream";

            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + filePath.getFileName() + "\"")
                .body(resource);

        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping("/{ticketId}/sla")
    public ResponseEntity<APIResponse<SLARecordResponse>> getSlaRecord(
            @PathVariable Long ticketId) {
        return ResponseEntity.ok(
            new APIResponse<>("SUCCESS", "Fetched SLA", service.getSlaRecord(ticketId)));
    }
}