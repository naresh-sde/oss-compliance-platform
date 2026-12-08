package com.naresh.osscompliance.service;

import com.naresh.osscompliance.domain.enums.LicenseRisk;
import com.naresh.osscompliance.dto.request.UpdatePolicyRequest;
import com.naresh.osscompliance.dto.response.PolicyResponse;

import java.util.List;

public interface LicensePolicyService {

    List<PolicyResponse> findAll();

    PolicyResponse findByLicenseId(String licenseId);

    PolicyResponse update(String licenseId, UpdatePolicyRequest request);

    LicenseRisk resolveRisk(String licenseId);
}
