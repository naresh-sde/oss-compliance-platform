package com.naresh.osscompliance.dto.response;

public record ScanSummary(
        int totalComponents,
        int allowed,
        int warn,
        int blocked,
        int unknown,
        int totalVulnerabilities,
        int critical,
        int high,
        int medium,
        int low
) {
}
