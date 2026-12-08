package com.naresh.osscompliance.exception;

public class ScanNotFoundException extends RuntimeException {

    public ScanNotFoundException(Long id) {
        super("Scan not found: " + id);
    }
}
