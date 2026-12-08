package com.naresh.osscompliance.repository;

import com.naresh.osscompliance.domain.ComponentFinding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComponentFindingRepository extends JpaRepository<ComponentFinding, Long> {

    List<ComponentFinding> findByComponentId(Long componentId);

    void deleteByComponentId(Long componentId);
}
