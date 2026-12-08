package com.naresh.osscompliance.dto.response;

public record FindingResponse(
        String cveId,
        String severity,
        double cvssScore,
        String summary
) {
}
