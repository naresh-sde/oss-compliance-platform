package com.naresh.osscompliance.repository;

import com.naresh.osscompliance.domain.LicensePolicy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LicensePolicyRepository extends JpaRepository<LicensePolicy, Long> {

    Optional<LicensePolicy> findByLicenseId(String licenseId);

    boolean existsByLicenseId(String licenseId);
}
