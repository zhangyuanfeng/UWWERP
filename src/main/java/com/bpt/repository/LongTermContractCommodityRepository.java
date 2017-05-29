package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.LongTermContract;
import com.bpt.entity.LongTermContractCommodity;

@Repository
public interface LongTermContractCommodityRepository extends CrudRepository<LongTermContractCommodity, Integer> {

	public LongTermContractCommodity findById(Integer id);

	public List<LongTermContractCommodity> findAll();
	
	public List<LongTermContractCommodity> findByLongTermContract(LongTermContract longTermContract);
}
