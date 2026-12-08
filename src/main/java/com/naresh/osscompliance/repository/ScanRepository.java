package com.naresh.osscompliance.repository;

import com.naresh.osscompliance.domain.Scan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScanRepository extends JpaRepository<Scan, Long> {
}
