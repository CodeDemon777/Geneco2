package com.geneco.service;

import com.geneco.exception.ResourceNotFoundException;
import com.geneco.model.PolicySimulation;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PolicySimulatorService {

  private final DataStoreService store;

  public PolicySimulatorService(DataStoreService store) {
    this.store = store;
  }

  public PolicySimulation runSimulation(PolicySimulation input) {
    String policyType = input.getPolicyType() != null ? input.getPolicyType() : "equal-pay";
    String focus = (input.getFocus() != null && !input.getFocus().isBlank()) ? input.getFocus() : "Corporate";
    String intensity = (input.getIntensity() != null && !input.getIntensity().isBlank()) ? input.getIntensity() : "moderate";
    double investment = Math.max(10000.0, input.getInvestment());
    int timeframe = Math.max(1, Math.min(15, input.getTimeframe() > 0 ? input.getTimeframe() : 5));

    double policyBaseRate = switch (policyType) {
      case "childcare" -> 0.068;
      case "parental-leave" -> 0.058;
      case "mentorship" -> 0.054;
      case "flexible-work" -> 0.051;
      default -> 0.062; // equal-pay
    };

    double intensityMult = switch (intensity.toLowerCase(Locale.ROOT)) {
      case "gradual" -> 0.85;
      case "aggressive" -> 1.32;
      default -> 1.08; // moderate
    };

    double focusMult = switch (focus.toLowerCase(Locale.ROOT)) {
      case "government" -> 1.15;
      case "community" -> 1.05;
      default -> 1.0;
    };

    double investmentBoost = Math.log10(investment / 10000.0) * 0.015;
    double annualPolicyRate = (policyBaseRate + investmentBoost) * intensityMult * focusMult;

    List<String> labels = new ArrayList<>();
    List<Double> withPolicy = new ArrayList<>();
    List<Double> withoutPolicy = new ArrayList<>();

    for (int yr = 0; yr <= timeframe; yr++) {
      labels.add("Year " + yr);
      double pVal = 100.0 * Math.pow(1.0 + annualPolicyRate, yr);
      double bVal = 100.0 * Math.pow(1.03, yr);
      withPolicy.add(round1(pVal));
      withoutPolicy.add(round1(bVal));
    }

    double finalIndex = withPolicy.get(withPolicy.size() - 1);
    double earningsLift = round1((finalIndex - 100.0) * 0.56);
    double participationLift = round1((finalIndex - 100.0) * 0.31);
    double leadershipLift = round1((finalIndex - 100.0) * 0.22);
    double gapReduction = round1(Math.min(16.5, (finalIndex - 100.0) * 0.26));
    double gdpImpact = round1((finalIndex - 100.0) * 0.032 * focusMult);
    double roi = round1(((earningsLift / 100.0) * 52400.0 * 180.0 / investment) * 100.0);

    double baselineEarnings = 52400.0;
    double projectedEarnings = Math.round(baselineEarnings * (1.0 + earningsLift / 100.0));
    double baselinePayGap = 19.2;
    double projectedPayGap = round1(Math.max(1.5, baselinePayGap - gapReduction));
    double baselineParticipation = 68.2;
    double projectedParticipation = round1(Math.min(96.0, baselineParticipation + participationLift));
    double baselineLeadership = 22.7;
    double projectedLeadership = round1(Math.min(52.0, baselineLeadership + leadershipLift));
    double productivityIdx = round1(100.0 + (finalIndex - 100.0) * 0.28);

    PolicySimulation sim = new PolicySimulation();
    sim.setName((input.getName() != null && !input.getName().isBlank())
        ? input.getName().trim()
        : formatPolicyLabel(policyType) + " (" + focus + ")");
    sim.setPolicyType(policyType);
    sim.setFocus(focus);
    sim.setInvestment(investment);
    sim.setTimeframe(timeframe);
    sim.setIntensity(intensity);
    sim.setLabels(labels);
    sim.setWithPolicySeries(withPolicy);
    sim.setWithoutPolicySeries(withoutPolicy);
    sim.setRoiPercentage(roi);
    sim.setWomensEarningsLiftPct(earningsLift);
    sim.setWorkforceParticipationLiftPct(participationLift);
    sim.setGdpImpactPct(gdpImpact);
    sim.setBaselineEarnings(baselineEarnings);
    sim.setProjectedEarnings(projectedEarnings);
    sim.setBaselinePayGapPct(baselinePayGap);
    sim.setProjectedPayGapPct(projectedPayGap);
    sim.setBaselineParticipationPct(baselineParticipation);
    sim.setProjectedParticipationPct(projectedParticipation);
    sim.setBaselineLeadershipPct(baselineLeadership);
    sim.setProjectedLeadershipPct(projectedLeadership);
    sim.setProductivityIndex(productivityIdx);
    sim.setCreatedAt(new Date());

    return store.save(sim, PolicySimulation::getId, PolicySimulation::setId, store.simulationsMap());
  }

  public List<PolicySimulation> getAllSimulations() {
    List<PolicySimulation> list = store.findAll(PolicySimulation.class, store.simulationsMap());
    list.sort(Comparator.comparing(PolicySimulation::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder())));
    return list;
  }

  public Optional<PolicySimulation> findById(String id) {
    return store.findById(id, PolicySimulation.class, store.simulationsMap());
  }

  public PolicySimulation getByIdOrThrow(String id) {
    return findById(id).orElseThrow(() -> new ResourceNotFoundException("Simulation not found with ID: " + id));
  }

  public Map<String, Object> compareSimulations(String sim1Id, String sim2Id) {
    PolicySimulation first = getByIdOrThrow(sim1Id);
    PolicySimulation second = getByIdOrThrow(sim2Id);

    Map<String, Object> deltas = new LinkedHashMap<>();
    deltas.put("roiDeltaPct", round1(second.getRoiPercentage() - first.getRoiPercentage()));
    deltas.put("earningsDeltaUsd", Math.round(second.getProjectedEarnings() - first.getProjectedEarnings()));
    deltas.put("payGapDeltaPct", round1(second.getProjectedPayGapPct() - first.getProjectedPayGapPct()));
    deltas.put("participationDeltaPct", round1(second.getProjectedParticipationPct() - first.getProjectedParticipationPct()));
    deltas.put("leadershipDeltaPct", round1(second.getProjectedLeadershipPct() - first.getProjectedLeadershipPct()));
    deltas.put("gdpImpactDeltaPct", round1(second.getGdpImpactPct() - first.getGdpImpactPct()));
    deltas.put("investmentDeltaUsd", Math.round(second.getInvestment() - first.getInvestment()));

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("simulation1", first);
    result.put("simulation2", second);
    result.put("deltas", deltas);
    return result;
  }

  private String formatPolicyLabel(String policyType) {
    return switch (policyType) {
      case "parental-leave" -> "Parental Leave Benefits";
      case "flexible-work" -> "Flexible Work Arrangements";
      case "childcare" -> "Childcare Subsidies";
      case "mentorship" -> "Women's Leadership Development";
      default -> "Equal Pay Legislation";
    };
  }

  private double round1(double val) {
    return Math.round(val * 10.0) / 10.0;
  }
}
