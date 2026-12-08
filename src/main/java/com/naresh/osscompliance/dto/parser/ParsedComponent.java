package com.naresh.osscompliance.dto.parser;

public record ParsedComponent(
        String name,
        String version,
        String purl,
        String licenseId
) {
}
