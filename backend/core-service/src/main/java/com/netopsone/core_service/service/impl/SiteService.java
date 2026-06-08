package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.dto.request.SiteRequestDTO;
import com.netopsone.core_service.dto.response.SiteResponseDTO;
import com.netopsone.core_service.exception.BadRequestException;
import com.netopsone.core_service.exception.ResourceNotFoundException;
import com.netopsone.core_service.mapper.SiteMapper;
import com.netopsone.core_service.model.Site;
import com.netopsone.core_service.repository.SiteRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SiteService {

    @Autowired
    private SiteRepository siteRepository;

    @Autowired
    private SiteMapper siteMapper;

    public List<SiteResponseDTO> getAllSites() {
        return siteRepository.findAll()
                .stream()
                .map(siteMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    public Optional<SiteResponseDTO> getSiteById(Long id) {
        return siteRepository.findById(id)
                .map(siteMapper::toResponseDTO);
    }

    public SiteResponseDTO createSite(SiteRequestDTO dto) {
        if (dto.getName() == null || dto.getName().isEmpty()) {
            throw new BadRequestException("Site name cannot be empty");
        }
        if (dto.getSiteCode() == null || dto.getSiteCode().isEmpty()) {
            throw new BadRequestException("Site code cannot be empty");
        }
        Site saved = siteRepository.save(siteMapper.toEntity(dto));
        return siteMapper.toResponseDTO(saved);
    }

    public SiteResponseDTO updateSite(Long id, SiteRequestDTO dto) {
        Site existing = siteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Site not found with ID: " + id));
        siteMapper.updateEntityFromRequest(dto, existing);
        return siteMapper.toResponseDTO(siteRepository.save(existing));
    }
}
