package com.geneco.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Document(collection = "advocacy_resources")
public class AdvocacyResource {

  @Id
  private String id;

  @NotBlank(message = "Story title is required")
  @Size(min = 3, max = 140, message = "Title must be between 3 and 140 characters")
  private String title;

  @NotBlank(message = "Category is required")
  private String category;

  private String author;

  @NotBlank(message = "Story content is required")
  @Size(min = 10, max = 5000, message = "Story content must be between 10 and 5000 characters")
  private String content;

  @JsonProperty("isAnonymous")
  private boolean isAnonymous;

  private int supports;
  private List<Comment> comments = new ArrayList<>();
  private Date createdAt;

  public AdvocacyResource() {
  }

  public AdvocacyResource(String id, String title, String category, String author, String content,
                          boolean isAnonymous, int supports, List<Comment> comments, Date createdAt) {
    this.id = id;
    this.title = title;
    this.category = category;
    this.author = author;
    this.content = content;
    this.isAnonymous = isAnonymous;
    this.supports = supports;
    this.comments = comments != null ? comments : new ArrayList<>();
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

  public String getCategory() {
    return category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public String getAuthor() {
    return author;
  }

  public void setAuthor(String author) {
    this.author = author;
  }

  public String getContent() {
    return content;
  }

  public void setContent(String content) {
    this.content = content;
  }

  @JsonProperty("isAnonymous")
  public boolean isAnonymous() {
    return isAnonymous;
  }

  @JsonProperty("isAnonymous")
  public void setAnonymous(boolean anonymous) {
    isAnonymous = anonymous;
  }

  public int getSupports() {
    return supports;
  }

  public void setSupports(int supports) {
    this.supports = supports;
  }

  public List<Comment> getComments() {
    if (comments == null) {
      comments = new ArrayList<>();
    }
    return comments;
  }

  public void setComments(List<Comment> comments) {
    this.comments = comments != null ? comments : new ArrayList<>();
  }

  public Date getCreatedAt() {
    return createdAt;
  }

  public void setCreatedAt(Date createdAt) {
    this.createdAt = createdAt;
  }

  public static class Comment {
    private String userId;
    private String text;
    private Date timestamp;

    public Comment() {
    }

    public Comment(String userId, String text, Date timestamp) {
      this.userId = userId;
      this.text = text;
      this.timestamp = timestamp;
    }

    public String getUserId() {
      return userId;
    }

    public void setUserId(String userId) {
      this.userId = userId;
    }

    public String getText() {
      return text;
    }

    public void setText(String text) {
      this.text = text;
    }

    public Date getTimestamp() {
      return timestamp;
    }

    public void setTimestamp(Date timestamp) {
      this.timestamp = timestamp;
    }
  }
}
