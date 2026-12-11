package com.geneco.model;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "opportunity_applications")
public class OpportunityApplication {

  @Id
  private String id;
  private String opportunityId;

  @NotBlank(message = "Full name is required")
  private String applicantName;

  @NotBlank(message = "Email is required")
  @Email(message = "Please enter a valid email address")
  private String applicantEmail;

  private String note;
  private String portfolioUrl;
  private Date submittedAt;

  public OpportunityApplication() {
  }

  public OpportunityApplication(String id, String opportunityId, String applicantName,
                                String applicantEmail, String note, String portfolioUrl,
                                Date submittedAt) {
    this.id = id;
    this.opportunityId = opportunityId;
    this.applicantName = applicantName;
    this.applicantEmail = applicantEmail;
    this.note = note;
    this.portfolioUrl = portfolioUrl;
    this.submittedAt = submittedAt;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getOpportunityId() {
    return opportunityId;
  }

  public void setOpportunityId(String opportunityId) {
    this.opportunityId = opportunityId;
  }

  public String getApplicantName() {
    return applicantName;
  }

  public void setApplicantName(String applicantName) {
    this.applicantName = applicantName;
  }

  public String getApplicantEmail() {
    return applicantEmail;
  }

  public void setApplicantEmail(String applicantEmail) {
    this.applicantEmail = applicantEmail;
  }

  public String getNote() {
    return note;
  }

  public void setNote(String note) {
    this.note = note;
  }

  public String getPortfolioUrl() {
    return portfolioUrl;
  }

  public void setPortfolioUrl(String portfolioUrl) {
    this.portfolioUrl = portfolioUrl;
  }

  public Date getSubmittedAt() {
    return submittedAt;
  }

  public void setSubmittedAt(Date submittedAt) {
    this.submittedAt = submittedAt;
  }
}
