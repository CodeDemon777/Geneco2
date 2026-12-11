package com.geneco.service;

import com.geneco.exception.ResourceNotFoundException;
import com.geneco.model.Opportunity;
import com.geneco.model.OpportunityApplication;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class OpportunitiesService {

  private final DataStoreService store;

  public OpportunitiesService(DataStoreService store) {
    this.store = store;
  }

  public Map<String, Object> searchOpportunities(String q, String type, String industry,
                                                   String location, String sortBy, int page, int size) {
    List<Opportunity> all = store.findAll(Opportunity.class, store.opportunitiesMap()).stream()
        .filter(Opportunity::isActive)
        .collect(Collectors.toList());

    String query = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
    String typeFilter = type == null ? "" : type.trim().toLowerCase(Locale.ROOT);
    String indFilter = industry == null ? "" : industry.trim().toLowerCase(Locale.ROOT);
    String locFilter = location == null ? "" : location.trim().toLowerCase(Locale.ROOT);

    List<Opportunity> filtered = all.stream()
        .filter(o -> query.isEmpty()
            || containsIgnoreCase(o.getTitle(), query)
            || containsIgnoreCase(o.getCompany(), query)
            || containsIgnoreCase(o.getDescription(), query)
            || containsIgnoreCase(o.getLocation(), query)
            || containsIgnoreCase(o.getIndustry(), query))
        .filter(o -> typeFilter.isEmpty() || matchesFlexible(o.getType(), typeFilter))
        .filter(o -> indFilter.isEmpty() || matchesIndustry(o.getIndustry(), indFilter))
        .filter(o -> locFilter.isEmpty() || matchesLocation(o.getLocation(), locFilter))
        .collect(Collectors.toList());

    String sort = sortBy == null ? "newest" : sortBy.trim().toLowerCase(Locale.ROOT);
    switch (sort) {
      case "deadline" -> filtered.sort(Comparator.comparing(Opportunity::getDeadline, Comparator.nullsLast(Comparator.naturalOrder())));
      case "relevant" -> filtered.sort(Comparator.comparingInt(Opportunity::getApplicantCount).reversed());
      default -> filtered.sort(Comparator.comparing(Opportunity::getPostedAt, Comparator.nullsLast(Comparator.reverseOrder())));
    }

    int safePage = Math.max(0, page);
    int safeSize = Math.min(Math.max(1, size), 50);
    int start = Math.min(safePage * safeSize, filtered.size());
    int end = Math.min(start + safeSize, filtered.size());

    Map<String, Object> result = new LinkedHashMap<>();
    result.put("items", filtered.subList(start, end));
    result.put("totalItems", filtered.size());
    result.put("page", safePage);
    result.put("size", safeSize);
    result.put("hasMore", end < filtered.size());
    return result;
  }

  public Opportunity getOpportunityById(String id) {
    return store.findById(id, Opportunity.class, store.opportunitiesMap())
        .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found with ID: " + id));
  }

  public Opportunity createOpportunity(Opportunity opportunity) {
    opportunity.setPostedAt(new Date());
    opportunity.setActive(true);
    return store.save(opportunity, Opportunity::getId, Opportunity::setId, store.opportunitiesMap());
  }

  public Map<String, Object> applyToOpportunity(String opportunityId, OpportunityApplication application) {
    Opportunity opportunity = getOpportunityById(opportunityId);
    application.setOpportunityId(opportunityId);
    application.setSubmittedAt(new Date());
    OpportunityApplication saved = store.save(application, OpportunityApplication::getId,
        OpportunityApplication::setId, store.applicationsMap());

    opportunity.setApplicantCount(opportunity.getApplicantCount() + 1);
    store.save(opportunity, Opportunity::getId, Opportunity::setId, store.opportunitiesMap());

    Map<String, Object> response = new LinkedHashMap<>();
    response.put("application", saved);
    response.put("opportunityTitle", opportunity.getTitle());
    response.put("company", opportunity.getCompany());
    response.put("message", "Application submitted successfully to " + opportunity.getCompany() + "!");
    return response;
  }

  private boolean containsIgnoreCase(String value, String needle) {
    return value != null && value.toLowerCase(Locale.ROOT).contains(needle);
  }

  private boolean matchesFlexible(String value, String filter) {
    if (value == null) return false;
    String v = value.toLowerCase(Locale.ROOT);
    if ("education".equals(filter)) {
      return v.contains("education") || v.contains("educational");
    }
    return v.equals(filter) || v.contains(filter);
  }

  private boolean matchesIndustry(String value, String filter) {
    if (value == null) return false;
    String v = value.toLowerCase(Locale.ROOT);
    if ("tech".equals(filter)) return v.contains("tech");
    return v.contains(filter);
  }

  private boolean matchesLocation(String value, String filter) {
    if (value == null) return false;
    String v = value.toLowerCase(Locale.ROOT);
    if ("us".equals(filter)) return v.contains("united states") || v.contains("us");
    return v.contains(filter);
  }
}
