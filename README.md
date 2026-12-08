# OSS License Compliance & Vulnerability Intelligence Platform

Ingest a **CycloneDX SBOM**, enforce a **license policy**, match known **vulnerabilities**, and produce an actionable compliance report — one API for supply-chain risk.

## Problem

Modern services pull in hundreds of transitive open-source dependencies. Teams must answer, on every release:

- Which **licenses** are we shipping, and do they violate policy?
- Which components carry **known CVEs**, and how severe are they?
- What's the aggregate **risk posture** of a build?

This platform ingests a Software Bill of Materials, resolves each component's license against a configurable policy, matches the component against a vulnerability catalog, and returns a single report.

## Architecture

```
                CycloneDX SBOM (JSON)
                        │
                        ▼
                 ScanController ──▶ ScanService
                        │               │
                        │               ├─▶ CycloneDxParser   (components)
                        │               ├─▶ LicensePolicyService (ALLOWED/WARN/BLOCKED/UNKNOWN)
                        │               └─▶ VulnerabilityMatcher (name + version → CVEs)
                        │               │
                        ▼               ▼
                     Report         PostgreSQL
              (summary + per-component findings)
```

## Tech Stack

- **Java 21**, **Spring Boot 3.3**
- **PostgreSQL** (Spring Data JPA) — scans, components, findings, policy, vulnerability catalog
- **MapStruct**, **Micrometer/Prometheus**, **springdoc-openapi**
- Docker Compose for local infrastructure

## Domain model

| Entity | Purpose |
|--------|---------|
| `Scan` | One SBOM ingestion (project, version, status, timestamp) |
| `SbomComponent` | A component in a scan (name, version, purl, license) |
| `ComponentFinding` | A matched vulnerability for a component (CVE, severity, CVSS) |
| `LicensePolicy` | Policy per license id → `ALLOWED` / `WARN` / `BLOCKED` / `UNKNOWN` |
| `VulnerabilityRecord` | Known-vulnerability catalog entry (package, version rule, CVE, severity) |

## License policy engine

Each component's declared license is resolved against `LicensePolicy`. Unknown licenses default to **`UNKNOWN`** (never silently `ALLOWED`). Defaults seeded on startup:

| License | Risk |
|---------|------|
| MIT, Apache-2.0, BSD-3-Clause | `ALLOWED` |
| MPL-2.0, LGPL-3.0 | `WARN` |
| GPL-3.0, AGPL-3.0 | `BLOCKED` |

Policies are fully configurable via the API.

## Vulnerability matching

A component matches a catalog entry when the package name is equal and the entry's `affectedVersion` is `*` (all versions) or exactly the component version. The catalog is seeded with well-known examples (e.g. `log4j-core 2.14.1` → `CVE-2021-44228`, `commons-text 1.9` → `CVE-2022-42889`) and can be extended.

## Quick Start

```bash
docker compose up -d
./mvnw spring-boot:run
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health

## API

**Ingest an SBOM**

```bash
curl -X POST http://localhost:8080/api/v1/scans \
  -H "Content-Type: application/json" \
  -d '{
    "projectName": "payments-service",
    "projectVersion": "1.4.0",
    "components": [
      { "name": "log4j-core", "version": "2.14.1", "purl": "pkg:maven/org.apache.logging.log4j/log4j-core@2.14.1", "licenseId": "Apache-2.0" },
      { "name": "commons-text", "version": "1.9", "purl": "pkg:maven/org.apache.commons/commons-text@1.9", "licenseId": "Apache-2.0" },
      { "name": "internal-tool", "version": "0.1.0", "purl": "pkg:generic/internal-tool@0.1.0", "licenseId": "GPL-3.0" }
    ]
  }'
```

CycloneDX field names are also accepted (`metadata.component.name`, `licenses[].license.id`). See `CycloneDxParser`.

```json
{
  "scanId": 1,
  "projectName": "payments-service",
  "status": "COMPLETED",
  "summary": {
    "totalComponents": 3,
    "allowed": 2,
    "warn": 0,
    "blocked": 1,
    "unknown": 0,
    "totalVulnerabilities": 2,
    "critical": 2,
    "high": 0,
    "medium": 0,
    "low": 0
  }
}
```

**Reports**

```bash
curl http://localhost:8080/api/v1/scans
curl http://localhost:8080/api/v1/scans/1
curl -X DELETE http://localhost:8080/api/v1/scans/1
```

**License policies**

```bash
curl http://localhost:8080/api/v1/policies
curl http://localhost:8080/api/v1/policies/GPL-3.0
curl -X PUT http://localhost:8080/api/v1/policies/MIT \
  -H "Content-Type: application/json" \
  -d '{ "risk": "WARN", "reason": "Temporarily restrict" }'
```

**Vulnerability catalog**

```bash
curl "http://localhost:8080/api/v1/vulnerabilities?packageName=log4j-core"
```

## Design decisions & trade-offs

- **Synchronous scan** — the SBOM is small and parsing is fast, so ingestion and scanning happen in one request. For large SBOMs this becomes an async job (queue + status polling), which the `Scan.status` field already anticipates.
- **Policy resolved per component, unknown never auto-allowed** — fail-safe default avoids shipping license risk silently.
- **Simple version rule (`*` or exact)** — deliberately conservative; production would use a real semver range engine and a live vulnerability feed (OSV/NVD) instead of a local catalog.
- **DB-backed vulnerability catalog** — trivially replaceable by an ingestion job from an external feed without changing the matcher contract.

## Testing

```bash
mvn test     # unit tests, no infrastructure needed
```

- `LicensePolicyEvaluatorTest` — risk resolution incl. unknown fallback.
- `VulnerabilityMatcherTest` — exact/`*` version matching.
- `CycloneDxParserTest` — CycloneDX and flat payload parsing.
- `ScanRepositoryIT` — **Testcontainers** PostgreSQL integration test (`disabledWithoutDocker = true`, auto-skips without Docker).

## Project Structure

```
src/main/java/com/naresh/osscompliance
├── config/        # OpenAPI, seed data initializer
├── controller/    # scans, policies, vulnerabilities
├── dto/           # request/response records
├── domain/        # JPA entities + enums
├── mapper/        # MapStruct
├── parser/        # CycloneDX SBOM parser
├── repository/    # Spring Data JPA
├── service/       # scan, policy, vulnerability services (+ impl)
├── engine/        # license policy evaluator, vulnerability matcher
├── exception/     # exceptions + ProblemDetail handler
├── web/           # correlation-id filter
└── constant/      # API paths
```

## Roadmap

- [ ] Async scanning with progress + webhook on completion
- [ ] Live feeds: OSV / NVD ingestion
- [ ] Semver range matching
- [ ] CI gate endpoint (`/gate`) returning pass/fail against thresholds
- [ ] Trend dashboard across scans

## License

MIT
