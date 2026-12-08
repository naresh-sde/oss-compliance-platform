package com.naresh.osscompliance.dto.response;

import java.util.List;

public record ComponentResponse(
        String name,
        String version,
        String purl,
        String licenseId,
        String licenseRisk,
        List<FindingResponse> findings
) {
}
