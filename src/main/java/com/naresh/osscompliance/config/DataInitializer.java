package com.naresh.osscompliance.config;

import com.naresh.osscompliance.domain.LicensePolicy;
import com.naresh.osscompliance.domain.VulnerabilityRecord;
import com.naresh.osscompliance.domain.enums.LicenseRisk;
import com.naresh.osscompliance.domain.enums.Severity;
import com.naresh.osscompliance.repository.LicensePolicyRepository;
import com.naresh.osscompliance.repository.VulnerabilityRecordRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Instant;
import java.util.List;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedData(LicensePolicyRepository policyRepository,
                                      VulnerabilityRecordRepository vulnerabilityRepository) {
        return args -> {
            seedPolicies(policyRepository);
            seedVulnerabilities(vulnerabilityRepository);
        };
    }

    private void seedPolicies(LicensePolicyRepository repository) {
        List<LicensePolicy> policies = List.of(
                policy("MIT", LicenseRisk.ALLOWED, "Permissive"),
                policy("Apache-2.0", LicenseRisk.ALLOWED, "Permissive with patent grant"),
                policy("BSD-3-Clause", LicenseRisk.ALLOWED, "Permissive"),
                policy("MPL-2.0", LicenseRisk.WARN, "Weak copyleft"),
                policy("LGPL-3.0", LicenseRisk.WARN, "Weak copyleft"),
                policy("GPL-3.0", LicenseRisk.BLOCKED, "Strong copyleft"),
                policy("AGPL-3.0", LicenseRisk.BLOCKED, "Strong copyleft with network clause")
        );
        for (LicensePolicy candidate : policies) {
            if (!repository.existsByLicenseId(candidate.getLicenseId())) {
                repository.save(candidate);
            }
        }
    }

    private void seedVulnerabilities(VulnerabilityRecordRepository repository) {
        List<VulnerabilityRecord> records = List.of(
                vulnerability("CVE-2021-44228", "log4j-core", "2.14.1", Severity.CRITICAL, 10.0,
                        "Log4Shell remote code execution in JNDI lookup"),
                vulnerability("CVE-2022-42889", "commons-text", "1.9", Severity.CRITICAL, 9.8,
                        "Text4Shell arbitrary code execution in StringSubstitutor"),
                vulnerability("CVE-2023-44487", "netty-codec-http2", "*", Severity.HIGH, 7.5,
                        "HTTP/2 Rapid Reset denial of service")
        );
        for (VulnerabilityRecord candidate : records) {
            if (!repository.existsByCveId(candidate.getCveId())) {
                repository.save(candidate);
            }
        }
    }

    private LicensePolicy policy(String licenseId, LicenseRisk risk, String reason) {
        LicensePolicy policy = new LicensePolicy();
        policy.setLicenseId(licenseId);
        policy.setRisk(risk);
        policy.setReason(reason);
        policy.setUpdatedAt(Instant.now());
        return policy;
    }

    private VulnerabilityRecord vulnerability(String cveId, String packageName, String affectedVersion,
                                              Severity severity, double cvssScore, String summary) {
        VulnerabilityRecord record = new VulnerabilityRecord();
        record.setCveId(cveId);
        record.setPackageName(packageName);
        record.setAffectedVersion(affectedVersion);
        record.setSeverity(severity);
        record.setCvssScore(cvssScore);
        record.setSummary(summary);
        return record;
    }
}
