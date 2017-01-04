package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.ContractCost;
import com.bpt.entity.ContractPayment;
import com.bpt.entity.ContractShipmentEvent;
import com.bpt.entity.Item;
import com.bpt.entity.User;



/**
 * @author zyf
 *
 */
@Repository

public interface ContractPaymentRepository extends CrudRepository<ContractPayment, Integer> {

	public ContractPayment findById(Integer id);
	
	public List<ContractPayment> findByPaymentStatus(Item status);
	
	public List<ContractPayment> findByContract(Contract contract);
}
