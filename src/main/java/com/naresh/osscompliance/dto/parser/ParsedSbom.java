package com.naresh.osscompliance.dto.parser;

import java.util.List;

public record ParsedSbom(
        String projectName,
        String projectVersion,
        List<ParsedComponent> components
) {
}
