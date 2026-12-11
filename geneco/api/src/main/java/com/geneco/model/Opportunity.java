package com.geneco.model;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "opportunities")
public class Opportunity {

  @Id
  private String id;

  @NotBlank(message = "Opportunity title is required")
  private String title;

  @NotBlank(message = "Opportunity type is required")
  private String type; // Job, Grant, Mentorship, Education

  @NotBlank(message = "Industry is required")
  private String industry;

  @NotBlank(message = "Location is required")
  private String location;

  @NotBlank(message = "Company or organization is required")
  private String company;

  @NotBlank(message = "Description is required")
  private String description;

  private String applicationLink;
  private Date deadline;
  private Date postedAt;
  private String salaryRange;
  private String commitment;
  private String eligibilityCriteria;
  private int applicantCount;
  private boolean isActive = true;

  public Opportunity() {
  }

  public Opportunity(String id, String title, String type, String industry, String location,
                     String company, String description, String applicationLink, Date deadline,
                     Date postedAt, String salaryRange, String commitment,
                     String eligibilityCriteria, int applicantCount, boolean isActive) {
    this.id = id;
    this.title = title;
    this.type = type;
    this.industry = industry;
    this.location = location;
    this.company = company;
    this.description = description;
    this.applicationLink = applicationLink;
    this.deadline = deadline;
    this.postedAt = postedAt;
    this.salaryRange = salaryRange;
    this.commitment = commitment;
    this.eligibilityCriteria = eligibilityCriteria;
    this.applicantCount = applicantCount;
    this.isActive = isActive;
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

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getIndustry() {
    return industry;
  }

  public void setIndustry(String industry) {
    this.industry = industry;
  }

  public String getLocation() {
    return location;
  }

  public void setLocation(String location) {
    this.location = location;
  }

  public String getCompany() {
    return company;
  }

  public void setCompany(String company) {
    this.company = company;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public String getApplicationLink() {
    return applicationLink;
  }

  public void setApplicationLink(String applicationLink) {
    this.applicationLink = applicationLink;
  }

  public Date getDeadline() {
    return deadline;
  }

  public void setDeadline(Date deadline) {
    this.deadline = deadline;
  }

  public Date getPostedAt() {
    return postedAt;
  }

  public void setPostedAt(Date postedAt) {
    this.postedAt = postedAt;
  }

  public String getSalaryRange() {
    return salaryRange;
  }

  public void setSalaryRange(String salaryRange) {
    this.salaryRange = salaryRange;
  }

  public String getCommitment() {
    return commitment;
  }

  public void setCommitment(String commitment) {
    this.commitment = commitment;
  }

  public String getEligibilityCriteria() {
    return eligibilityCriteria;
  }

  public void setEligibilityCriteria(String eligibilityCriteria) {
    this.eligibilityCriteria = eligibilityCriteria;
  }

  public int getApplicantCount() {
    return applicantCount;
  }

  public void setApplicantCount(int applicantCount) {
    this.applicantCount = applicantCount;
  }

  public boolean isActive() {
    return isActive;
  }

  public void setActive(boolean active) {
    isActive = active;
  }
}
