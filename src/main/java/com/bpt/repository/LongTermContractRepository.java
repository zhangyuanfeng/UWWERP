package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.LongTermContract;

@Repository
public interface LongTermContractRepository extends CrudRepository<LongTermContract, Integer> {

	public LongTermContract findById(Integer id);

	public List<LongTermContract> findAll();
}
