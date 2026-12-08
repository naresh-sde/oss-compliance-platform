package com.naresh.osscompliance.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.naresh.osscompliance.constant.ApiPaths;
import com.naresh.osscompliance.dto.response.ScanReportResponse;
import com.naresh.osscompliance.dto.response.ScanSummaryResponse;
import com.naresh.osscompliance.service.ScanService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.SCANS)
public class ScanController {

    private final ScanService service;

    public ScanController(ScanService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ScanReportResponse ingest(@RequestBody JsonNode sbom) {
        return service.ingest(sbom);
    }

    @GetMapping
    public List<ScanSummaryResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ScanReportResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
