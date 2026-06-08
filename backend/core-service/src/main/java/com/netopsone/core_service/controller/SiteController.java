package com.netopsone.core_service.controller;

import com.netopsone.core_service.dto.request.SiteRequestDTO;
import com.netopsone.core_service.dto.response.SiteResponseDTO;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.service.impl.SiteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/sites")
public class SiteController {

    @Autowired
    private SiteService siteService;

    @GetMapping
    public ResponseEntity<List<SiteResponseDTO>> getAllSites() {
        return ResponseEntity.ok(siteService.getAllSites());
    }

    @GetMapping("/{siteID}")
    public ResponseEntity<SiteResponseDTO> getSite(@PathVariable Long siteID) {
        return ResponseEntity.ok(
            siteService.getSiteById(siteID)
                .orElseThrow(() -> new ResourceNotFoundException("Site not found with ID: " + siteID))
        );
    }

    @PostMapping
    public ResponseEntity<SiteResponseDTO> createSite(@RequestBody SiteRequestDTO dto) {
        return ResponseEntity.ok(siteService.createSite(dto));
    }

    @PutMapping("/{siteID}")
    public ResponseEntity<SiteResponseDTO> updateSite(
            @PathVariable Long siteID,
            @RequestBody SiteRequestDTO dto) {
        return ResponseEntity.ok(siteService.updateSite(siteID, dto));
    }
}
