package com.naresh.osscompliance.domain;

import com.naresh.osscompliance.domain.enums.LicenseRisk;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "sbom_components")
public class SbomComponent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scan_id", nullable = false)
    private Long scanId;

    @Column(nullable = false)
    private String name;

    private String version;

    private String purl;

    @Column(name = "license_id")
    private String licenseId;

    @Enumerated(EnumType.STRING)
    @Column(name = "license_risk", nullable = false)
    private LicenseRisk licenseRisk;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getScanId() {
        return scanId;
    }

    public void setScanId(Long scanId) {
        this.scanId = scanId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getPurl() {
        return purl;
    }

    public void setPurl(String purl) {
        this.purl = purl;
    }

    public String getLicenseId() {
        return licenseId;
    }

    public void setLicenseId(String licenseId) {
        this.licenseId = licenseId;
    }

    public LicenseRisk getLicenseRisk() {
        return licenseRisk;
    }

    public void setLicenseRisk(LicenseRisk licenseRisk) {
        this.licenseRisk = licenseRisk;
    }
}
