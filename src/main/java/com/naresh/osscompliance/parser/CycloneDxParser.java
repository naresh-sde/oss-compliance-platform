package com.naresh.osscompliance.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.naresh.osscompliance.dto.parser.ParsedComponent;
import com.naresh.osscompliance.dto.parser.ParsedSbom;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CycloneDxParser {

    private static final String UNKNOWN_PROJECT = "unknown-project";

    public ParsedSbom parse(JsonNode sbom) {
        if (sbom == null || !sbom.isObject()) {
            throw new IllegalArgumentException("SBOM payload must be a JSON object");
        }

        String projectName = UNKNOWN_PROJECT;
        String projectVersion = null;

        JsonNode metadataComponent = sbom.path("metadata").path("component");
        if (metadataComponent.isObject()) {
            projectName = textOrDefault(metadataComponent.path("name"), projectName);
            projectVersion = textOrNull(metadataComponent.path("version"));
        }
        if (sbom.hasNonNull("projectName")) {
            projectName = sbom.get("projectName").asText();
        }
        if (sbom.hasNonNull("projectVersion")) {
            projectVersion = sbom.get("projectVersion").asText();
        }

        List<ParsedComponent> components = new ArrayList<>();
        JsonNode componentsNode = sbom.path("components");
        if (componentsNode.isArray()) {
            for (JsonNode node : componentsNode) {
                components.add(toComponent(node));
            }
        }

        return new ParsedSbom(projectName, projectVersion, components);
    }

    private ParsedComponent toComponent(JsonNode node) {
        return new ParsedComponent(
                textOrNull(node.path("name")),
                textOrNull(node.path("version")),
                textOrNull(node.path("purl")),
                extractLicenseId(node)
        );
    }

    private String extractLicenseId(JsonNode node) {
        if (node.hasNonNull("licenseId")) {
            return node.get("licenseId").asText();
        }
        JsonNode licenses = node.path("licenses");
        if (licenses.isArray() && !licenses.isEmpty()) {
            JsonNode license = licenses.get(0).path("license");
            if (license.hasNonNull("id")) {
                return license.get("id").asText();
            }
            if (license.hasNonNull("name")) {
                return license.get("name").asText();
            }
        }
        return null;
    }

    private String textOrDefault(JsonNode node, String fallback) {
        return node != null && node.isTextual() && !node.asText().isBlank() ? node.asText() : fallback;
    }

    private String textOrNull(JsonNode node) {
        return node != null && node.isTextual() && !node.asText().isBlank() ? node.asText() : null;
    }
}
