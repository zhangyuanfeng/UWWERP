package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface ContractCostRepository extends CrudRepository<ContractCost, Integer> {

	public ContractCost findById(Integer id);
	
	public List<ContractCost> findByContract(Contract contract);


}
