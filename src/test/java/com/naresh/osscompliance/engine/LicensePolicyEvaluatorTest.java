package com.naresh.osscompliance.engine;

import com.naresh.osscompliance.domain.LicensePolicy;
import com.naresh.osscompliance.domain.enums.LicenseRisk;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LicensePolicyEvaluatorTest {

    private final LicensePolicyEvaluator evaluator = new LicensePolicyEvaluator();

    @Test
    void knownLicenseReturnsPolicyRisk() {
        LicensePolicy policy = new LicensePolicy();
        policy.setLicenseId("GPL-3.0");
        policy.setRisk(LicenseRisk.BLOCKED);

        assertThat(evaluator.resolve("GPL-3.0", policy)).isEqualTo(LicenseRisk.BLOCKED);
    }

    @Test
    void unknownLicenseWithMissingPolicyIsUnknown() {
        assertThat(evaluator.resolve("Proprietary-1.0", null)).isEqualTo(LicenseRisk.UNKNOWN);
    }

    @Test
    void blankLicenseIsUnknown() {
        LicensePolicy policy = new LicensePolicy();
        policy.setRisk(LicenseRisk.ALLOWED);

        assertThat(evaluator.resolve("  ", policy)).isEqualTo(LicenseRisk.UNKNOWN);
        assertThat(evaluator.resolve(null, policy)).isEqualTo(LicenseRisk.UNKNOWN);
    }
}
