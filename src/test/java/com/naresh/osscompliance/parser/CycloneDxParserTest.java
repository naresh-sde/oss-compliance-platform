package com.naresh.osscompliance.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.naresh.osscompliance.dto.parser.ParsedSbom;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CycloneDxParserTest {

    private final CycloneDxParser parser = new CycloneDxParser();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void parsesCycloneDxDocument() throws Exception {
        String json = """
                {
                  "metadata": { "component": { "name": "payments", "version": "1.0.0" } },
                  "components": [
                    {
                      "name": "log4j-core",
                      "version": "2.14.1",
                      "purl": "pkg:maven/org.apache.logging.log4j/log4j-core@2.14.1",
                      "licenses": [ { "license": { "id": "Apache-2.0" } } ]
                    }
                  ]
                }
                """;
        JsonNode node = objectMapper.readTree(json);

        ParsedSbom sbom = parser.parse(node);

        assertThat(sbom.projectName()).isEqualTo("payments");
        assertThat(sbom.projectVersion()).isEqualTo("1.0.0");
        assertThat(sbom.components()).hasSize(1);
        assertThat(sbom.components().get(0).licenseId()).isEqualTo("Apache-2.0");
        assertThat(sbom.components().get(0).name()).isEqualTo("log4j-core");
    }

    @Test
    void parsesFlatPayload() throws Exception {
        String json = """
                {
                  "projectName": "orders",
                  "projectVersion": "2.0.0",
                  "components": [
                    { "name": "guava", "version": "32.0.0", "licenseId": "Apache-2.0" }
                  ]
                }
                """;

        ParsedSbom sbom = parser.parse(objectMapper.readTree(json));

        assertThat(sbom.projectName()).isEqualTo("orders");
        assertThat(sbom.components().get(0).licenseId()).isEqualTo("Apache-2.0");
    }

    @Test
    void rejectsNonObjectPayload() throws Exception {
        JsonNode array = objectMapper.readTree("[1,2,3]");

        assertThatThrownBy(() -> parser.parse(array))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
