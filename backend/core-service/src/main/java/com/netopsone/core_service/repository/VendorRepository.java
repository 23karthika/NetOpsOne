package com.netopsone.core_service.repository;

import com.netopsone.core_service.model.VendorRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VendorRepository extends JpaRepository<VendorRecord, Long> {
}
