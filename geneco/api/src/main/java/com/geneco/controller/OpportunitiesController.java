package com.geneco.controller;

import com.geneco.model.Opportunity;
import com.geneco.model.OpportunityApplication;
import com.geneco.service.OpportunitiesService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/opportunities")
public class OpportunitiesController {

  private final OpportunitiesService opportunitiesService;

  public OpportunitiesController(OpportunitiesService opportunitiesService) {
    this.opportunitiesService = opportunitiesService;
  }

  @GetMapping
  public Map<String, Object> listOpportunities(
      @RequestParam(required = false) String q,
      @RequestParam(required = false) String type,
      @RequestParam(required = false) String industry,
      @RequestParam(required = false) String location,
      @RequestParam(defaultValue = "newest") String sortBy,
      @RequestParam(defaultValue = "0") int page,
      @RequestParam(defaultValue = "6") int size) {
    return opportunitiesService.searchOpportunities(q, type, industry, location, sortBy, page, size);
  }

  @GetMapping("/{id}")
  public Opportunity getOpportunity(@PathVariable String id) {
    return opportunitiesService.getOpportunityById(id);
  }

  @PostMapping
  public ResponseEntity<Opportunity> createOpportunity(@Valid @RequestBody Opportunity opportunity) {
    return ResponseEntity.status(HttpStatus.CREATED).body(opportunitiesService.createOpportunity(opportunity));
  }

  @PostMapping("/{id}/apply")
  public ResponseEntity<Map<String, Object>> applyToOpportunity(
      @PathVariable String id,
      @Valid @RequestBody OpportunityApplication application) {
    return ResponseEntity.status(HttpStatus.CREATED).body(opportunitiesService.applyToOpportunity(id, application));
  }
}
