package com.geneco.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "advocacy_campaigns")
public class AdvocacyCampaign {

  @Id
  private String id;
  private String title;
  private String summary;
  private String category;
  private int targetSupporters;
  private int currentSupporters;
  private String status;
  private Date createdAt;

  public AdvocacyCampaign() {
  }

  public AdvocacyCampaign(String id, String title, String summary, String category,
                          int targetSupporters, int currentSupporters, String status, Date createdAt) {
    this.id = id;
    this.title = title;
    this.summary = summary;
    this.category = category;
    this.targetSupporters = targetSupporters;
    this.currentSupporters = currentSupporters;
    this.status = status;
    this.createdAt = createdAt;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getSummary() {
    return summary;
  }

  public void setSummary(String summary) {
    this.summary = summary;
  }

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public int getTargetSupporters() {
    return targetSupporters;
  }

  public void setTargetSupporters(int targetSupporters) {
    this.targetSupporters = targetSupporters;
  }

  public int getCurrentSupporters() {
    return currentSupporters;
  }

  public void setCurrentSupporters(int currentSupporters) {
    this.currentSupporters = currentSupporters;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    this.status = status;
  }

  public Date getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Date createdAt) {
    this.createdAt = createdAt;
  }
}
