package com.geneco.controller;

import com.geneco.exception.BadRequestException;
import com.geneco.model.PayEquityData;
import com.geneco.service.PayEquityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pay-equity")
public class PayEquityController {

  private final PayEquityService payEquityService;

  public PayEquityController(PayEquityService payEquityService) {
    this.payEquityService = payEquityService;
  }

  @GetMapping
  public List<PayEquityData> getAll() {
    return payEquityService.getAllPayEquityData();
  }

  @GetMapping("/industry/{industry}")
  public List<PayEquityData> getPayEquityByIndustry(@PathVariable String industry) {
    return payEquityService.getPayEquityByIndustry(industry);
  }

  @GetMapping("/region/{region}")
  public List<PayEquityData> getPayEquityByRegion(@PathVariable String region) {
    return payEquityService.getPayEquityByRegion(region);
  }

  @GetMapping("/stats")
  public Map<String, Object> getSummaryStats() {
    return payEquityService.getSummaryStats();
  }

  @PostMapping("/compare")
  public Map<String, Object> compareSalary(@RequestBody Map<String, Object> payload) {
    String jobTitle = getString(payload, "jobTitle");
    String industry = getString(payload, "industry");
    String gender = getString(payload, "gender");
    String location = getString(payload, "location");

    if (jobTitle.isBlank() || industry.isBlank() || location.isBlank()) {
      throw new BadRequestException("Job title, industry, and location are required.");
    }

    int experience = parseInt(payload.get("experience"), 0);
    double salary = parseDouble(payload.get("salary"), -1);
    if (salary <= 0) {
      throw new BadRequestException("Please enter a valid positive annual salary.");
    }

    boolean saveSubmission = payload.get("saveSubmission") == null || Boolean.parseBoolean(String.valueOf(payload.get("saveSubmission")));
    return payEquityService.compareSalary(jobTitle, industry, experience, salary, gender, location, saveSubmission);
  }

  private String getString(Map<String, Object> map, String key) {
    Object v = map.get(key);
    return v == null ? "" : String.valueOf(v).trim();
  }

  private int parseInt(Object v, int fallback) {
    if (v == null) return fallback;
    try {
      return Integer.parseInt(String.valueOf(v).trim());
    } catch (NumberFormatException e) {
      return fallback;
    }
  }

  private double parseDouble(Object v, double fallback) {
    if (v == null) return fallback;
    try {
      return Double.parseDouble(String.valueOf(v).trim());
    } catch (NumberFormatException e) {
      return fallback;
    }
  }
}
