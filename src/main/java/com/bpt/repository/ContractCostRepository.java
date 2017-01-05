package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;

@Repository

public interface ContractCostRepository extends CrudRepository<ContractCost, Integer> {

	public ContractCost findById(Integer id);

	public List<ContractCost> findByContract(Contract contract);

}
