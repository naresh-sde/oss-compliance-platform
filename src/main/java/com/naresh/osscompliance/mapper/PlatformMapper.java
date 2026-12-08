package com.naresh.osscompliance.mapper;

import com.naresh.osscompliance.domain.ComponentFinding;
import com.naresh.osscompliance.domain.LicensePolicy;
import com.naresh.osscompliance.domain.VulnerabilityRecord;
import com.naresh.osscompliance.dto.response.FindingResponse;
import com.naresh.osscompliance.dto.response.PolicyResponse;
import com.naresh.osscompliance.dto.response.VulnerabilityResponse;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PlatformMapper {

    PolicyResponse toPolicyResponse(LicensePolicy policy);

    VulnerabilityResponse toVulnerabilityResponse(VulnerabilityRecord record);

    FindingResponse toFindingResponse(ComponentFinding finding);
}
