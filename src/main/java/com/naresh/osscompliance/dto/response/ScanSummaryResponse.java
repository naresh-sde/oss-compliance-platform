package com.naresh.osscompliance.dto.response;

import java.time.Instant;

public record ScanSummaryResponse(
        Long scanId,
        String projectName,
        String projectVersion,
        String status,
        Instant createdAt
) {
}
