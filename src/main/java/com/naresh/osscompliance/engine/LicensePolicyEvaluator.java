package com.naresh.osscompliance.engine;

import com.naresh.osscompliance.domain.LicensePolicy;
import com.naresh.osscompliance.domain.enums.LicenseRisk;
import org.springframework.stereotype.Component;

@Component
public class LicensePolicyEvaluator {

    public LicenseRisk resolve(String licenseId, LicensePolicy policy) {
        if (licenseId == null || licenseId.isBlank()) {
            return LicenseRisk.UNKNOWN;
        }
        if (policy == null) {
            return LicenseRisk.UNKNOWN;
        }
        return policy.getRisk();
    }
}
