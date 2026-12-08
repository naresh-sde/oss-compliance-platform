package com.naresh.osscompliance.exception;

public class LicensePolicyNotFoundException extends RuntimeException {

    public LicensePolicyNotFoundException(String licenseId) {
        super("License policy not found: " + licenseId);
    }
}
