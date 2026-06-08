package com.netopsone.core_service.service;

import com.netopsone.core_service.dto.request.EdgeNodeRequestDTO;
import com.netopsone.core_service.dto.response.EdgeNodeResponseDTO;
import java.util.List;
import java.util.Optional;

public interface EdgeNodeService {
    List<EdgeNodeResponseDTO> getNodesBySite(Long siteID);
    Optional<EdgeNodeResponseDTO> getNodeById(Long id);
    EdgeNodeResponseDTO createNode(Long siteID, EdgeNodeRequestDTO dto);
    EdgeNodeResponseDTO updateNode(Long id, EdgeNodeRequestDTO dto);
}
