package com.geneco.repository;

import com.geneco.model.Opportunity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OpportunitiesRepository extends MongoRepository<Opportunity, String> {
  List<Opportunity> findByTypeIgnoreCase(String type);

  List<Opportunity> findByIndustryIgnoreCase(String industry);

  List<Opportunity> findByIsActiveTrueOrderByPostedAtDesc();
}
