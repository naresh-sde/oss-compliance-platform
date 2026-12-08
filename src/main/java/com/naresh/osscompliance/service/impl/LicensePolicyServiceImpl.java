package com.naresh.osscompliance.service.impl;

import com.naresh.osscompliance.domain.LicensePolicy;
import com.naresh.osscompliance.domain.enums.LicenseRisk;
import com.naresh.osscompliance.dto.request.UpdatePolicyRequest;
import com.naresh.osscompliance.dto.response.PolicyResponse;
import com.naresh.osscompliance.engine.LicensePolicyEvaluator;
import com.naresh.osscompliance.exception.LicensePolicyNotFoundException;
import com.naresh.osscompliance.mapper.PlatformMapper;
import com.naresh.osscompliance.repository.LicensePolicyRepository;
import com.naresh.osscompliance.service.LicensePolicyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class LicensePolicyServiceImpl implements LicensePolicyService {

    private final LicensePolicyRepository repository;
    private final PlatformMapper mapper;
    private final LicensePolicyEvaluator evaluator;

    public LicensePolicyServiceImpl(LicensePolicyRepository repository,
                                    PlatformMapper mapper,
                                    LicensePolicyEvaluator evaluator) {
        this.repository = repository;
        this.mapper = mapper;
        this.evaluator = evaluator;
    }

    @Override
    @Transactional(readOnly = true)
    public List<PolicyResponse> findAll() {
        return repository.findAll().stream().map(mapper::toPolicyResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyResponse findByLicenseId(String licenseId) {
        return mapper.toPolicyResponse(getPolicy(licenseId));
    }

    @Override
    @Transactional
    public PolicyResponse update(String licenseId, UpdatePolicyRequest request) {
        LicenseRisk risk = parseRisk(request.risk());
        LicensePolicy policy = repository.findByLicenseId(licenseId).orElseGet(() -> {
            LicensePolicy created = new LicensePolicy();
            created.setLicenseId(licenseId);
            return created;
        });
        policy.setRisk(risk);
        policy.setReason(request.reason());
        policy.setUpdatedAt(Instant.now());
        return mapper.toPolicyResponse(repository.save(policy));
    }

    @Override
    @Transactional(readOnly = true)
    public LicenseRisk resolveRisk(String licenseId) {
        if (licenseId == null || licenseId.isBlank()) {
            return LicenseRisk.UNKNOWN;
        }
        LicensePolicy policy = repository.findByLicenseId(licenseId).orElse(null);
        return evaluator.resolve(licenseId, policy);
    }

    private LicensePolicy getPolicy(String licenseId) {
        return repository.findByLicenseId(licenseId)
                .orElseThrow(() -> new LicensePolicyNotFoundException(licenseId));
    }

    private LicenseRisk parseRisk(String risk) {
        try {
            return LicenseRisk.valueOf(risk.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid license risk: " + risk);
        }
    }
}
