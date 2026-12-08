package com.naresh.osscompliance.repository;

import com.naresh.osscompliance.domain.SbomComponent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SbomComponentRepository extends JpaRepository<SbomComponent, Long> {

    List<SbomComponent> findByScanIdOrderById(Long scanId);

    void deleteByScanId(Long scanId);
}
