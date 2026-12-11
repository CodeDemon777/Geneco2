package com.geneco.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;

import java.util.concurrent.TimeUnit;

@Configuration
public class MongoConfig {

  @Value("${spring.data.mongodb.uri:mongodb://localhost:27017/geneco}")
  private String mongoUri;

  @Value("${geneco.storage.mongo-timeout-ms:2000}")
  private int timeoutMs;

  @Bean
  public MongoClient mongoClient() {
    ConnectionString connectionString = new ConnectionString(mongoUri);
    MongoClientSettings settings = MongoClientSettings.builder()
        .applyConnectionString(connectionString)
        .applyToClusterSettings(builder ->
            builder.serverSelectionTimeout(timeoutMs, TimeUnit.MILLISECONDS))
        .applyToSocketSettings(builder -> builder
            .connectTimeout(timeoutMs, TimeUnit.MILLISECONDS)
            .readTimeout(Math.max(timeoutMs * 2, 4000), TimeUnit.MILLISECONDS))
        .build();
    return MongoClients.create(settings);
  }

  @Bean
  public MongoTemplate mongoTemplate(MongoClient mongoClient) {
    ConnectionString connectionString = new ConnectionString(mongoUri);
    String database = connectionString.getDatabase();
    if (database == null || database.isBlank()) {
      database = "geneco";
    }
    return new MongoTemplate(mongoClient, database);
  }
}
