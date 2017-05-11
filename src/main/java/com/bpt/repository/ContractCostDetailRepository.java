package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;

@Repository
public interface ContractCostDetailRepository extends CrudRepository<ContractCostDetail, Integer> {

	public ContractCostDetail findById(Integer id);
	
	public ContractCostDetail findByCostAndComponentName(ContractCost cost, String componentName);
	
	public List<ContractCostDetail> findByCost(ContractCost cost);
}
