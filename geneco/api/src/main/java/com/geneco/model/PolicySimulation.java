package com.geneco.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Document(collection = "policy_simulations")
public class PolicySimulation {

  @Id
  private String id;

  private String name;

  @NotBlank(message = "Policy type is required")
  private String policyType; // equal-pay, parental-leave, flexible-work, childcare, mentorship

  private String focus; // Corporate, Government, Community

  @Min(value = 10000, message = "Investment must be at least $10,000")
  @Max(value = 100000000, message = "Investment cannot exceed $100,000,000")
  private double investment;

  @Min(value = 1, message = "Timeframe must be at least 1 year")
  @Max(value = 15, message = "Timeframe cannot exceed 15 years")
  private int timeframe;

  private String intensity; // gradual, moderate, aggressive

  private List<String> labels = new ArrayList<>();
  private List<Double> withPolicySeries = new ArrayList<>();
  private List<Double> withoutPolicySeries = new ArrayList<>();

  private double roiPercentage;
  private double womensEarningsLiftPct;
  private double workforceParticipationLiftPct;
  private double gdpImpactPct;

  private double baselineEarnings;
  private double projectedEarnings;
  private double baselinePayGapPct;
  private double projectedPayGapPct;
  private double baselineParticipationPct;
  private double projectedParticipationPct;
  private double baselineLeadershipPct;
  private double projectedLeadershipPct;
  private double productivityIndex;

  private Date createdAt;

  public PolicySimulation() {
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getPolicyType() {
    return policyType;
  }

  public void setPolicyType(String policyType) {
    this.policyType = policyType;
  }

  public String getFocus() {
    return focus;
  }

  public void setFocus(String focus) {
    this.focus = focus;
  }

  public double getInvestment() {
    return investment;
  }

  public void setInvestment(double investment) {
    this.investment = investment;
  }

  public int getTimeframe() {
    return timeframe;
  }

  public void setTimeframe(int timeframe) {
    this.timeframe = timeframe;
  }

  public String getIntensity() {
    return intensity;
  }

  public void setIntensity(String intensity) {
    this.intensity = intensity;
  }

  public List<String> getLabels() {
    return labels;
  }

  public void setLabels(List<String> labels) {
    this.labels = labels;
  }

  public List<Double> getWithPolicySeries() {
    return withPolicySeries;
  }

  public void setWithPolicySeries(List<Double> withPolicySeries) {
    this.withPolicySeries = withPolicySeries;
  }

  public List<Double> getWithoutPolicySeries() {
    return withoutPolicySeries;
  }

  public void setWithoutPolicySeries(List<Double> withoutPolicySeries) {
    this.withoutPolicySeries = withoutPolicySeries;
  }

  public double getRoiPercentage() {
    return roiPercentage;
  }

  public void setRoiPercentage(double roiPercentage) {
    this.roiPercentage = roiPercentage;
  }

  public double getWomensEarningsLiftPct() {
    return womensEarningsLiftPct;
  }

  public void setWomensEarningsLiftPct(double womensEarningsLiftPct) {
    this.womensEarningsLiftPct = womensEarningsLiftPct;
  }

  public double getWorkforceParticipationLiftPct() {
    return workforceParticipationLiftPct;
  }

  public void setWorkforceParticipationLiftPct(double workforceParticipationLiftPct) {
    this.workforceParticipationLiftPct = workforceParticipationLiftPct;
  }

  public double getGdpImpactPct() {
    return gdpImpactPct;
  }

  public void setGdpImpactPct(double gdpImpactPct) {
    this.gdpImpactPct = gdpImpactPct;
  }

  public double getBaselineEarnings() {
    return baselineEarnings;
  }

  public void setBaselineEarnings(double baselineEarnings) {
    this.baselineEarnings = baselineEarnings;
  }

  public double getProjectedEarnings() {
    return projectedEarnings;
  }

  public void setProjectedEarnings(double projectedEarnings) {
    this.projectedEarnings = projectedEarnings;
  }

  public double getBaselinePayGapPct() {
    return baselinePayGapPct;
  }

  public void setBaselinePayGapPct(double baselinePayGapPct) {
    this.baselinePayGapPct = baselinePayGapPct;
  }

  public double getProjectedPayGapPct() {
    return projectedPayGapPct;
  }

  public void setProjectedPayGapPct(double projectedPayGapPct) {
    this.projectedPayGapPct = projectedPayGapPct;
  }

  public double getBaselineParticipationPct() {
    return baselineParticipationPct;
  }

  public void setBaselineParticipationPct(double baselineParticipationPct) {
    this.baselineParticipationPct = baselineParticipationPct;
  }

  public double getProjectedParticipationPct() {
    return projectedParticipationPct;
  }

  public void setProjectedParticipationPct(double projectedParticipationPct) {
    this.projectedParticipationPct = projectedParticipationPct;
  }

  public double getBaselineLeadershipPct() {
    return baselineLeadershipPct;
  }

  public void setBaselineLeadershipPct(double baselineLeadershipPct) {
    this.baselineLeadershipPct = baselineLeadershipPct;
  }

  public double getProjectedLeadershipPct() {
    return projectedLeadershipPct;
  }

  public void setProjectedLeadershipPct(double projectedLeadershipPct) {
    this.projectedLeadershipPct = projectedLeadershipPct;
  }

  public double getProductivityIndex() {
    return productivityIndex;
  }

  public void setProductivityIndex(double productivityIndex) {
    this.productivityIndex = productivityIndex;
  }

  public Date getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Date createdAt) {
    this.createdAt = createdAt;
  }
}
