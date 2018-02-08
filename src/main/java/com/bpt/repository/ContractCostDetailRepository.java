package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractCostDetail;
import com.bpt.entity.ContractShipmentEvent;

@Repository
public interface ContractCostDetailRepository extends CrudRepository<ContractCostDetail, Integer> {

	public ContractCostDetail findById(Integer id);

	public List<ContractCostDetail> findByCost(ContractCost cost);
	
	public ContractCostDetail findByDatabaseNameAndDatabaseId(String databaseName, Integer databaseId);
	
	@Transactional
	public void deleteByCost(ContractCost contractCost);

}
