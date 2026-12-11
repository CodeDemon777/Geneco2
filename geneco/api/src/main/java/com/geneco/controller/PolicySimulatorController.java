package com.geneco.controller;

import com.geneco.model.PolicySimulation;
import com.geneco.service.PolicySimulatorService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/policy-simulator")
public class PolicySimulatorController {

  private final PolicySimulatorService policySimulatorService;

  public PolicySimulatorController(PolicySimulatorService policySimulatorService) {
    this.policySimulatorService = policySimulatorService;
  }

  @GetMapping
  public List<PolicySimulation> getAllSimulations() {
    return policySimulatorService.getAllSimulations();
  }

  @PostMapping("/simulate")
  public PolicySimulation runSimulation(@Valid @RequestBody PolicySimulation input) {
    return policySimulatorService.runSimulation(input);
  }

  @GetMapping("/{id}")
  public PolicySimulation getSimulation(@PathVariable String id) {
    return policySimulatorService.getByIdOrThrow(id);
  }

  @PostMapping("/compare")
  public Map<String, Object> compare(
      @RequestParam String simulation1Id,
      @RequestParam String simulation2Id) {
    return policySimulatorService.compareSimulations(simulation1Id, simulation2Id);
  }
}
