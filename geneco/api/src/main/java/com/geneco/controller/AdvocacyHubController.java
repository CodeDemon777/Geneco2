package com.geneco.controller;

import com.geneco.model.AdvocacyCampaign;
import com.geneco.model.AdvocacyResource;
import com.geneco.service.AdvocacyHubService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/advocacy")
public class AdvocacyHubController {

  private final AdvocacyHubService advocacyHubService;

  public AdvocacyHubController(AdvocacyHubService advocacyHubService) {
    this.advocacyHubService = advocacyHubService;
  }

  @PostMapping("/stories")
  public ResponseEntity<AdvocacyResource> createStory(@Valid @RequestBody AdvocacyResource story) {
    return ResponseEntity.status(HttpStatus.CREATED).body(advocacyHubService.createStory(story));
  }

  @GetMapping("/stories")
  public List<AdvocacyResource> getAllStories(
      @RequestParam(defaultValue = "recent") String sortBy,
      @RequestParam(required = false) String category) {
    return advocacyHubService.getAllStories(sortBy, category);
  }

  @GetMapping("/stories/{id}")
  public AdvocacyResource getStory(@PathVariable String id) {
    return advocacyHubService.getStoryById(id);
  }

  @PutMapping("/stories/{id}/support")
  public AdvocacyResource addSupport(@PathVariable String id) {
    return advocacyHubService.addSupport(id);
  }

  @PutMapping("/stories/{id}/comment")
  public AdvocacyResource addCommentQuery(
      @PathVariable String id,
      @RequestParam(defaultValue = "Community Ally") String userId,
      @RequestParam String text) {
    return advocacyHubService.addComment(id, userId, text);
  }

  @PostMapping("/stories/{id}/comments")
  public AdvocacyResource addCommentBody(
      @PathVariable String id,
      @RequestBody Map<String, String> body) {
    return advocacyHubService.addComment(id, body.get("userId"), body.get("text"));
  }

  @GetMapping("/campaigns")
  public List<AdvocacyCampaign> getCampaigns() {
    return advocacyHubService.getCampaigns();
  }

  @PostMapping("/campaigns/{id}/join")
  public AdvocacyCampaign joinCampaign(@PathVariable String id) {
    return advocacyHubService.joinCampaign(id);
  }

  @PostMapping("/newsletter/subscribe")
  public Map<String, Object> subscribeNewsletter(@RequestBody Map<String, String> body) {
    return advocacyHubService.subscribeNewsletter(body.get("email"));
  }
}
