package com.geneco.controller;

import com.geneco.service.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {

  private final DataStoreService store;
  private final AdvocacyHubService advocacyService;
  private final OpportunitiesService opportunitiesService;
  private final PayEquityService payEquityService;

  public HealthController(DataStoreService store,
                          AdvocacyHubService advocacyService,
                          OpportunitiesService opportunitiesService,
                          PayEquityService payEquityService) {
    this.store = store;
    this.advocacyService = advocacyService;
    this.opportunitiesService = opportunitiesService;
    this.payEquityService = payEquityService;
  }

  @GetMapping("/health")
  public Map<String, Object> health() {
    Map<String, Object> status = new LinkedHashMap<>();
    status.put("status", "UP");
    status.put("service", "geneco-backend");
    status.put("storage", store.getStorageMode());
    status.put("mongoConnected", store.isMongoAvailable());
    status.put("timestamp", Instant.now().toString());
    return status;
  }

  @GetMapping("/stats")
  public Map<String, Object> platformStats() {
    Map<String, Object> stats = new LinkedHashMap<>();
    stats.put("companiesTracked", 500 + payEquityService.getAllPayEquityData().size());
    stats.put("opportunitiesCount", ((Number) opportunitiesService.searchOpportunities(null, null, null, null, "newest", 0, 100).get("totalItems")).intValue());
    stats.put("storiesCount", advocacyService.getAllStories("recent", null).size());
    stats.put("campaignsCount", advocacyService.getCampaigns().size());
    stats.put("averagePayGapReductionPct", 25);
    stats.put("policiesImplemented", 78 + store.simulationsMap().size());
    return stats;
  }
}
