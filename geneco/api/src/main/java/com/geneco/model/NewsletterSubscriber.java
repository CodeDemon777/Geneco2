package com.geneco.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

@Document(collection = "newsletter_subscribers")
public class NewsletterSubscriber {

  @Id
  private String id;
  private String email;
  private Date subscribedAt;

  public NewsletterSubscriber() {
  }

  public NewsletterSubscriber(String id, String email, Date subscribedAt) {
    this.id = id;
    this.email = email;
    this.subscribedAt = subscribedAt;
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public Date getSubscribedAt() {
    return subscribedAt;
  }

  public void setSubscribedAt(Date subscribedAt) {
    this.subscribedAt = subscribedAt;
  }
}
