package com.netopsone.core_service.service.impl;

import com.netopsone.core_service.dto.response.VendorResponseDTO;
import com.netopsone.core_service.mapper.VendorMapper;
import com.netopsone.core_service.repository.VendorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class VendorService {

    @Autowired
    private VendorRepository vendorRepository;

    @Autowired
    private VendorMapper vendorMapper;

    public List<VendorResponseDTO> getAllVendors() {
        return vendorRepository.findAll()
                .stream()
                .map(vendorMapper::toResponseDTO)
                .collect(Collectors.toList());
    }
}
