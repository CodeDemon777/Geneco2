package com.geneco.repository;

import com.geneco.model.PolicySimulation;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PolicySimulatorRepository extends MongoRepository<PolicySimulation, String> {
  List<PolicySimulation> findByOrderByCreatedAtDesc();
}
