package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contract;
import com.bpt.entity.User;



/**
 * @author 周昌旭
 *
 */
@Repository

public interface ContractRepository extends CrudRepository<Contract, Integer> {

	public Contract findById(Integer id);
	
	public Contract findByContractId(String contractid);

	public List<Contract> findAll();

}
