package com.naresh.osscompliance.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.naresh.osscompliance.domain.ComponentFinding;
import com.naresh.osscompliance.domain.SbomComponent;
import com.naresh.osscompliance.domain.Scan;
import com.naresh.osscompliance.domain.VulnerabilityRecord;
import com.naresh.osscompliance.domain.enums.LicenseRisk;
import com.naresh.osscompliance.domain.enums.ScanStatus;
import com.naresh.osscompliance.domain.enums.Severity;
import com.naresh.osscompliance.dto.parser.ParsedComponent;
import com.naresh.osscompliance.dto.parser.ParsedSbom;
import com.naresh.osscompliance.dto.response.ComponentResponse;
import com.naresh.osscompliance.dto.response.FindingResponse;
import com.naresh.osscompliance.dto.response.ScanReportResponse;
import com.naresh.osscompliance.dto.response.ScanSummary;
import com.naresh.osscompliance.dto.response.ScanSummaryResponse;
import com.naresh.osscompliance.engine.VulnerabilityMatcher;
import com.naresh.osscompliance.exception.ScanNotFoundException;
import com.naresh.osscompliance.mapper.PlatformMapper;
import com.naresh.osscompliance.parser.CycloneDxParser;
import com.naresh.osscompliance.repository.ComponentFindingRepository;
import com.naresh.osscompliance.repository.SbomComponentRepository;
import com.naresh.osscompliance.repository.ScanRepository;
import com.naresh.osscompliance.repository.VulnerabilityRecordRepository;
import com.naresh.osscompliance.service.LicensePolicyService;
import com.naresh.osscompliance.service.ScanService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
public class ScanServiceImpl implements ScanService {

    private final ScanRepository scanRepository;
    private final SbomComponentRepository componentRepository;
    private final ComponentFindingRepository findingRepository;
    private final VulnerabilityRecordRepository vulnerabilityRepository;
    private final CycloneDxParser parser;
    private final LicensePolicyService policyService;
    private final VulnerabilityMatcher matcher;
    private final PlatformMapper mapper;

    public ScanServiceImpl(ScanRepository scanRepository,
                           SbomComponentRepository componentRepository,
                           ComponentFindingRepository findingRepository,
                           VulnerabilityRecordRepository vulnerabilityRepository,
                           CycloneDxParser parser,
                           LicensePolicyService policyService,
                           VulnerabilityMatcher matcher,
                           PlatformMapper mapper) {
        this.scanRepository = scanRepository;
        this.componentRepository = componentRepository;
        this.findingRepository = findingRepository;
        this.vulnerabilityRepository = vulnerabilityRepository;
        this.parser = parser;
        this.policyService = policyService;
        this.matcher = matcher;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public ScanReportResponse ingest(JsonNode sbom) {
        ParsedSbom parsed = parser.parse(sbom);

        Scan scan = new Scan();
        scan.setProjectName(parsed.projectName());
        scan.setProjectVersion(parsed.projectVersion());
        scan.setStatus(ScanStatus.COMPLETED);
        scan.setCreatedAt(Instant.now());
        scan = scanRepository.save(scan);

        for (ParsedComponent parsedComponent : parsed.components()) {
            SbomComponent component = new SbomComponent();
            component.setScanId(scan.getId());
            component.setName(parsedComponent.name());
            component.setVersion(parsedComponent.version());
            component.setPurl(parsedComponent.purl());
            component.setLicenseId(parsedComponent.licenseId());
            component.setLicenseRisk(policyService.resolveRisk(parsedComponent.licenseId()));
            component = componentRepository.save(component);

            List<VulnerabilityRecord> matches = matcher.match(
                    parsedComponent.name(),
                    parsedComponent.version(),
                    vulnerabilityRepository.findByPackageName(parsedComponent.name()));

            for (VulnerabilityRecord record : matches) {
                ComponentFinding finding = new ComponentFinding();
                finding.setComponentId(component.getId());
                finding.setCveId(record.getCveId());
                finding.setSeverity(record.getSeverity());
                finding.setCvssScore(record.getCvssScore());
                finding.setSummary(record.getSummary());
                findingRepository.save(finding);
            }
        }

        return buildReport(scan);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ScanSummaryResponse> findAll() {
        return scanRepository.findAll().stream()
                .map(scan -> new ScanSummaryResponse(
                        scan.getId(),
                        scan.getProjectName(),
                        scan.getProjectVersion(),
                        scan.getStatus().name(),
                        scan.getCreatedAt()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ScanReportResponse findById(Long id) {
        return buildReport(getScan(id));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Scan scan = getScan(id);
        for (SbomComponent component : componentRepository.findByScanIdOrderById(id)) {
            findingRepository.deleteByComponentId(component.getId());
        }
        componentRepository.deleteByScanId(id);
        scanRepository.delete(scan);
    }

    private ScanReportResponse buildReport(Scan scan) {
        List<SbomComponent> components = componentRepository.findByScanIdOrderById(scan.getId());

        int allowed = 0;
        int warn = 0;
        int blocked = 0;
        int unknownLicenses = 0;
        int critical = 0;
        int high = 0;
        int medium = 0;
        int low = 0;
        int totalVulnerabilities = 0;

        List<ComponentResponse> componentResponses = new ArrayList<>();

        for (SbomComponent component : components) {
            LicenseRisk risk = component.getLicenseRisk();
            if (risk == LicenseRisk.ALLOWED) {
                allowed++;
            } else if (risk == LicenseRisk.WARN) {
                warn++;
            } else if (risk == LicenseRisk.BLOCKED) {
                blocked++;
            } else {
                unknownLicenses++;
            }

            List<FindingResponse> findings = new ArrayList<>();
            for (ComponentFinding finding : findingRepository.findByComponentId(component.getId())) {
                findings.add(mapper.toFindingResponse(finding));
                totalVulnerabilities++;
                Severity severity = finding.getSeverity();
                if (severity == Severity.CRITICAL) {
                    critical++;
                } else if (severity == Severity.HIGH) {
                    high++;
                } else if (severity == Severity.MEDIUM) {
                    medium++;
                } else if (severity == Severity.LOW) {
                    low++;
                }
            }

            componentResponses.add(new ComponentResponse(
                    component.getName(),
                    component.getVersion(),
                    component.getPurl(),
                    component.getLicenseId(),
                    risk.name(),
                    findings));
        }

        ScanSummary summary = new ScanSummary(
                components.size(),
                allowed,
                warn,
                blocked,
                unknownLicenses,
                totalVulnerabilities,
                critical,
                high,
                medium,
                low);

        return new ScanReportResponse(
                scan.getId(),
                scan.getProjectName(),
                scan.getProjectVersion(),
                scan.getStatus().name(),
                scan.getCreatedAt(),
                summary,
                componentResponses);
    }

    private Scan getScan(Long id) {
        return scanRepository.findById(id).orElseThrow(() -> new ScanNotFoundException(id));
    }
}
