package com.naresh.osscompliance.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdatePolicyRequest(
        @NotBlank String risk,
        String reason
) {
}
