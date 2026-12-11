package com.geneco.repository;

import com.geneco.model.PayEquityData;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PayEquityRepository extends MongoRepository<PayEquityData, String> {
  List<PayEquityData> findByIndustryIgnoreCase(String industry);

  List<PayEquityData> findByRegionIgnoreCase(String region);
}
