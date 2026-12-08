package com.naresh.osscompliance.dto.response;

import java.time.Instant;
import java.util.List;

public record ScanReportResponse(
        Long scanId,
        String projectName,
        String projectVersion,
        String status,
        Instant createdAt,
        ScanSummary summary,
        List<ComponentResponse> components
) {
}
