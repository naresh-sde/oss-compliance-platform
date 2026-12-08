package com.naresh.osscompliance.dto.response;

import java.time.Instant;

public record PolicyResponse(
        Long id,
        String licenseId,
        String risk,
        String reason,
        Instant updatedAt
) {
}
