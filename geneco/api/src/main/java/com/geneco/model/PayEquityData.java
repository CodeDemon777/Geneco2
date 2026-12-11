package com.geneco.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "pay_equity_data")
public class PayEquityData {

  @Id
  private String id;
  private String jobTitle;
  private String industry;
  private String region;
  private Integer experienceYears;
  private Double salary;
  private String gender;
  private Double maleAvgSalary;
  private Double femaleAvgSalary;
  private Double payGapPercentage;
  private String companyId;
  private Date createdAt;

  public PayEquityData() {
  }

  public PayEquityData(String id, String jobTitle, String industry, String region,
                       Integer experienceYears, Double salary, String gender,
                       Double maleAvgSalary, Double femaleAvgSalary,
                       Double payGapPercentage, String companyId, Date createdAt) {
    this.id = id;
    this.jobTitle = jobTitle;
    this.industry = industry;
    this.region = region;
    this.experienceYears = experienceYears;
    this.salary = salary;
    this.gender = gender;
    this.maleAvgSalary = maleAvgSalary;
    this.femaleAvgSalary = femaleAvgSalary;
    this.payGapPercentage = payGapPercentage;
    this.companyId = companyId;
    this.createdAt = createdAt;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getJobTitle() {
    return jobTitle;
  }

  public void setJobTitle(String jobTitle) {
    this.jobTitle = jobTitle;
  }

  public String getIndustry() {
    return industry;
  }

  public void setIndustry(String industry) {
    this.industry = industry;
  }

  public String getRegion() {
    return region;
  }

  public void setRegion(String region) {
    this.region = region;
  }

  public Integer getExperienceYears() {
    return experienceYears;
  }

  public void setExperienceYears(Integer experienceYears) {
    this.experienceYears = experienceYears;
  }

  public Double getSalary() {
    return salary;
  }

  public void setSalary(Double salary) {
    this.salary = salary;
  }

  public String getGender() {
    return gender;
  }

  public void setGender(String gender) {
    this.gender = gender;
  }

  public Double getMaleAvgSalary() {
    return maleAvgSalary;
  }

  public void setMaleAvgSalary(Double maleAvgSalary) {
    this.maleAvgSalary = maleAvgSalary;
  }

  public Double getFemaleAvgSalary() {
    return femaleAvgSalary;
  }

  public void setFemaleAvgSalary(Double femaleAvgSalary) {
    this.femaleAvgSalary = femaleAvgSalary;
  }

  public Double getPayGapPercentage() {
    return payGapPercentage;
  }

  public void setPayGapPercentage(Double payGapPercentage) {
    this.payGapPercentage = payGapPercentage;
  }

  public String getCompanyId() {
    return companyId;
  }

  public void setCompanyId(String companyId) {
    this.companyId = companyId;
  }

  public Date getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Date createdAt) {
    this.createdAt = createdAt;
  }
}
