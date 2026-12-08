package com.naresh.osscompliance.controller;

import com.naresh.osscompliance.constant.ApiPaths;
import com.naresh.osscompliance.dto.request.UpdatePolicyRequest;
import com.naresh.osscompliance.dto.response.PolicyResponse;
import com.naresh.osscompliance.service.LicensePolicyService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.POLICIES)
public class PolicyController {

    private final LicensePolicyService service;

    public PolicyController(LicensePolicyService service) {
        this.service = service;
    }

    @GetMapping
    public List<PolicyResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{licenseId}")
    public PolicyResponse findByLicenseId(@PathVariable String licenseId) {
        return service.findByLicenseId(licenseId);
    }

    @PutMapping("/{licenseId}")
    public PolicyResponse update(@PathVariable String licenseId,
                                 @Valid @RequestBody UpdatePolicyRequest request) {
        return service.update(licenseId, request);
    }
}
