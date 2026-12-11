package com.geneco.service;

import com.geneco.exception.BadRequestException;
import com.geneco.exception.ResourceNotFoundException;
import com.geneco.model.AdvocacyCampaign;
import com.geneco.model.AdvocacyResource;
import com.geneco.model.NewsletterSubscriber;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class AdvocacyHubService {

  private final DataStoreService store;

  @Value("${geneco.advocacy.max-comments-per-story:100}")
  private int maxCommentsPerStory;

  public AdvocacyHubService(DataStoreService store) {
    this.store = store;
  }

  public AdvocacyResource createStory(AdvocacyResource story) {
    if (story.isAnonymous() || story.getAuthor() == null || story.getAuthor().isBlank()) {
      story.setAuthor(story.isAnonymous() ? "Anonymous" : "Community Member");
    }
    story.setCreatedAt(new Date());
    story.setSupports(0);
    if (story.getComments() == null) {
      story.setComments(new ArrayList<>());
    }
    return store.save(story, AdvocacyResource::getId, AdvocacyResource::setId, store.storiesMap());
  }

  public List<AdvocacyResource> getAllStories(String sortBy, String category) {
    List<AdvocacyResource> list = store.findAll(AdvocacyResource.class, store.storiesMap());

    if (category != null && !category.isBlank() && !"all".equalsIgnoreCase(category)) {
      String normCat = category.trim().toLowerCase(Locale.ROOT);
      list = list.stream()
          .filter(s -> s.getCategory() != null && s.getCategory().toLowerCase(Locale.ROOT).contains(normCat))
          .collect(Collectors.toList());
    }

    String sort = sortBy == null ? "recent" : sortBy.trim().toLowerCase(Locale.ROOT);
    Comparator<AdvocacyResource> comparator = switch (sort) {
      case "popular", "mostpopular" -> Comparator.comparingInt(AdvocacyResource::getSupports).reversed()
          .thenComparing(AdvocacyResource::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
      case "discussed", "mostdiscussed" -> Comparator.comparingInt((AdvocacyResource s) -> s.getComments().size()).reversed()
          .thenComparingInt(AdvocacyResource::getSupports).reversed();
      default -> Comparator.comparing(AdvocacyResource::getCreatedAt, Comparator.nullsLast(Comparator.reverseOrder()));
    };

    list.sort(comparator);
    return list;
  }

  public AdvocacyResource getStoryById(String id) {
    return store.findById(id, AdvocacyResource.class, store.storiesMap())
        .orElseThrow(() -> new ResourceNotFoundException("Story not found with ID: " + id));
  }

  public AdvocacyResource addSupport(String id) {
    AdvocacyResource story = getStoryById(id);
    story.setSupports(story.getSupports() + 1);
    return store.save(story, AdvocacyResource::getId, AdvocacyResource::setId, store.storiesMap());
  }

  public AdvocacyResource addComment(String storyId, String userId, String text) {
    if (text == null || text.trim().isEmpty()) {
      throw new BadRequestException("Comment text cannot be empty.");
    }
    AdvocacyResource story = getStoryById(storyId);
    if (story.getComments().size() >= maxCommentsPerStory) {
      throw new BadRequestException("This story has reached the maximum number of comments.");
    }
    String displayAuthor = (userId == null || userId.isBlank()) ? "Community Ally" : userId.trim();
    story.getComments().add(new AdvocacyResource.Comment(displayAuthor, text.trim(), new Date()));
    return store.save(story, AdvocacyResource::getId, AdvocacyResource::setId, store.storiesMap());
  }

  public List<AdvocacyCampaign> getCampaigns() {
    List<AdvocacyCampaign> list = store.findAll(AdvocacyCampaign.class, store.campaignsMap());
    list.sort(Comparator.comparingInt(AdvocacyCampaign::getCurrentSupporters).reversed());
    return list;
  }

  public AdvocacyCampaign joinCampaign(String campaignId) {
    AdvocacyCampaign campaign = store.findById(campaignId, AdvocacyCampaign.class, store.campaignsMap())
        .orElseThrow(() -> new ResourceNotFoundException("Campaign not found with ID: " + campaignId));
    campaign.setCurrentSupporters(campaign.getCurrentSupporters() + 1);
    return store.save(campaign, AdvocacyCampaign::getId, AdvocacyCampaign::setId, store.campaignsMap());
  }

  public Map<String, Object> subscribeNewsletter(String email) {
    if (email == null || !email.contains("@") || email.trim().length() < 5) {
      throw new BadRequestException("Please provide a valid email address.");
    }
    String normalized = email.trim().toLowerCase(Locale.ROOT);
    boolean already = store.findAll(NewsletterSubscriber.class, store.subscribersMap()).stream()
        .anyMatch(s -> normalized.equalsIgnoreCase(s.getEmail()));

    if (!already) {
      NewsletterSubscriber sub = new NewsletterSubscriber(null, normalized, new Date());
      store.save(sub, NewsletterSubscriber::getId, NewsletterSubscriber::setId, store.subscribersMap());
    }

    Map<String, Object> resp = new LinkedHashMap<>();
    resp.put("subscribed", true);
    resp.put("alreadySubscribed", already);
    resp.put("email", normalized);
    resp.put("message", already
        ? "You're already subscribed to GenEco updates!"
        : "Welcome to the GenEco movement! Check your inbox for our latest insights.");
    return resp;
  }
}
