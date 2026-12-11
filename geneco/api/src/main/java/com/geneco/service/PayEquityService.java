package com.geneco.service;

import com.geneco.model.PayEquityData;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class PayEquityService {

  private final DataStoreService store;

  public PayEquityService(DataStoreService store) {
    this.store = store;
  }

  public List<PayEquityData> getAllPayEquityData() {
    return store.findAll(PayEquityData.class, store.payEquityMap());
  }

  public List<PayEquityData> getPayEquityByIndustry(String industry) {
    String norm = normalizeIndustry(industry);
    return store.findAll(PayEquityData.class, store.payEquityMap()).stream()
        .filter(d -> d.getIndustry() != null && d.getIndustry().toLowerCase(Locale.ROOT).contains(norm.toLowerCase(Locale.ROOT)))
        .collect(Collectors.toList());
  }

  public List<PayEquityData> getPayEquityByRegion(String region) {
    String norm = region == null ? "" : region.trim().toLowerCase(Locale.ROOT);
    return store.findAll(PayEquityData.class, store.payEquityMap()).stream()
        .filter(d -> d.getRegion() != null && d.getRegion().toLowerCase(Locale.ROOT).contains(norm))
        .collect(Collectors.toList());
  }

  public Map<String, Object> getSummaryStats() {
    List<PayEquityData> all = getAllPayEquityData();
    Map<String, List<PayEquityData>> byIndustry = all.stream()
        .filter(d -> d.getIndustry() != null)
        .collect(Collectors.groupingBy(PayEquityData::getIndustry));

    List<Map<String, Object>> industryBreakdown = new ArrayList<>();
    for (Map.Entry<String, List<PayEquityData>> entry : byIndustry.entrySet()) {
      double avgMale = entry.getValue().stream()
          .mapToDouble(d -> d.getMaleAvgSalary() != null ? d.getMaleAvgSalary() : 85000)
          .average().orElse(85000);
      double avgFemale = entry.getValue().stream()
          .mapToDouble(d -> d.getFemaleAvgSalary() != null ? d.getFemaleAvgSalary() : 70000)
          .average().orElse(70000);
      double avgGap = entry.getValue().stream()
          .mapToDouble(d -> d.getPayGapPercentage() != null ? d.getPayGapPercentage() : 16.0)
          .average().orElse(16.0);

      Map<String, Object> row = new LinkedHashMap<>();
      row.put("industry", entry.getKey());
      row.put("maleAvgSalary", Math.round(avgMale));
      row.put("femaleAvgSalary", Math.round(avgFemale));
      row.put("payGapPercentage", round1(avgGap));
      row.put("sampleSize", entry.getValue().size());
      industryBreakdown.add(row);
    }

    industryBreakdown.sort(Comparator.comparingDouble(m -> -((Number) m.get("payGapPercentage")).doubleValue()));

    double overallGap = all.stream()
        .mapToDouble(d -> d.getPayGapPercentage() != null ? d.getPayGapPercentage() : 16.0)
        .average().orElse(16.2);

    Map<String, Object> stats = new LinkedHashMap<>();
    stats.put("totalSubmissions", all.size());
    stats.put("nationalAverageGapPct", 18.0);
    stats.put("platformAverageGapPct", round1(overallGap));
    stats.put("industryBreakdown", industryBreakdown);
    return stats;
  }

  public Map<String, Object> compareSalary(String jobTitle, String industry, int experienceYears,
                                           double salary, String gender, String location, boolean saveSubmission) {
    String normIndustry = normalizeIndustry(industry);
    List<PayEquityData> matches = getPayEquityByIndustry(normIndustry);

    double baseMale = matches.stream()
        .filter(d -> d.getMaleAvgSalary() != null)
        .mapToDouble(PayEquityData::getMaleAvgSalary)
        .average().orElse(getDefaultBaseForIndustry(normIndustry));

    double baseGap = matches.stream()
        .filter(d -> d.getPayGapPercentage() != null)
        .mapToDouble(PayEquityData::getPayGapPercentage)
        .average().orElse(16.5);

    // Adjust benchmark smoothly for years of experience (baseline ~5 years)
    double expFactor = 1.0 + Math.max(-0.25, Math.min(0.65, (experienceYears - 5) * 0.045));
    double locFactor = computeLocationFactor(location);

    long maleAvg = Math.round(baseMale * expFactor * locFactor);
    long femaleAvg = Math.round(maleAvg * (1.0 - (baseGap / 100.0)));
    long industryAvg = Math.round((maleAvg + femaleAvg) / 2.0);
    double payGapPct = round1(((double) (maleAvg - femaleAvg) / maleAvg) * 100.0);

    double referenceBenchmark = "male".equalsIgnoreCase(gender) ? maleAvg
        : ("female".equalsIgnoreCase(gender) ? femaleAvg : industryAvg);
    double deltaFromAvgPct = round1(((salary - industryAvg) / industryAvg) * 100.0);
    double deltaFromDemographicPct = round1(((salary - referenceBenchmark) / referenceBenchmark) * 100.0);

    if (saveSubmission) {
      PayEquityData record = new PayEquityData(
          null,
          jobTitle,
          normIndustry,
          location,
          experienceYears,
          salary,
          gender,
          (double) maleAvg,
          (double) femaleAvg,
          payGapPct,
          "community-submission",
          new Date()
      );
      store.save(record, PayEquityData::getId, PayEquityData::setId, store.payEquityMap());
    }

    String comparisonLabel = deltaFromAvgPct >= 0
        ? String.format("%.1f%% above", deltaFromAvgPct)
        : String.format("%.1f%% below", Math.abs(deltaFromAvgPct));

    String insight = String.format(
        "Based on your profile as a %s in %s with %d years of experience in %s, your compensation is %s the market average ($%,d). The observed gender pay gap for this benchmark is %.1f%% (compared to the 18.0%% national baseline).",
        jobTitle, normIndustry, experienceYears, location, comparisonLabel, industryAvg, payGapPct
    );

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("jobTitle", jobTitle);
    result.put("industry", normIndustry);
    result.put("location", location);
    result.put("experienceYears", experienceYears);
    result.put("userSalary", Math.round(salary));
    result.put("industryAverage", industryAvg);
    result.put("maleAverage", maleAvg);
    result.put("femaleAverage", femaleAvg);
    result.put("payGapPercentage", payGapPct);
    result.put("nationalAverageGapPct", 18.0);
    result.put("deltaFromAveragePct", deltaFromAvgPct);
    result.put("deltaFromDemographicPct", deltaFromDemographicPct);
    result.put("recommendedTargetSalary", Math.round(maleAvg * 1.02));
    result.put("insight", insight);
    return result;
  }

  private String normalizeIndustry(String industry) {
    if (industry == null || industry.isBlank()) return "Technology";
    return switch (industry.trim().toLowerCase(Locale.ROOT)) {
      case "tech", "technology" -> "Technology";
      case "finance" -> "Finance";
      case "healthcare" -> "Healthcare";
      case "education" -> "Education";
      case "retail" -> "Retail";
      case "manufacturing" -> "Manufacturing";
      default -> "Other";
    };
  }

  private double getDefaultBaseForIndustry(String industry) {
    return switch (industry) {
      case "Technology" -> 115000.0;
      case "Finance" -> 104000.0;
      case "Healthcare" -> 91000.0;
      case "Manufacturing" -> 89000.0;
      case "Retail" -> 76000.0;
      case "Education" -> 69000.0;
      default -> 82000.0;
    };
  }

  private double computeLocationFactor(String location) {
    if (location == null) return 1.0;
    String l = location.toLowerCase(Locale.ROOT);
    if (l.contains("san francisco") || l.contains("new york") || l.contains("nyc") || l.contains("seattle") || l.contains("zurich")) {
      return 1.15;
    }
    if (l.contains("london") || l.contains("boston") || l.contains("austin") || l.contains("toronto")) {
      return 1.07;
    }
    if (l.contains("remote")) {
      return 1.02;
    }
    return 1.0;
  }

  private double round1(double val) {
    return Math.round(val * 10.0) / 10.0;
  }
}
