package com.naresh.osscompliance.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.naresh.osscompliance.dto.response.ScanReportResponse;
import com.naresh.osscompliance.dto.response.ScanSummaryResponse;

import java.util.List;

public interface ScanService {

    ScanReportResponse ingest(JsonNode sbom);

    List<ScanSummaryResponse> findAll();

    ScanReportResponse findById(Long id);

    void delete(Long id);
}
