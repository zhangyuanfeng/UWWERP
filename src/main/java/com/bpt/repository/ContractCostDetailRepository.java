package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractResourcePrice;

@Repository
public interface ContractCostDetailRepository extends CrudRepository<ContractCostDetail, Integer> {

	public ContractCostDetail findById(Integer id);
	
	public ContractCostDetail findByCostAndResourcePrice(ContractCost cost, ContractResourcePrice resourcePrice);
	
	public List<ContractCostDetail> findByCost(ContractCost cost);
	
	@Transactional
	public void deleteByResourcePrice(ContractResourcePrice contractid);
}
