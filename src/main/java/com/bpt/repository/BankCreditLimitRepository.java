package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BankCreditLimit;

@Repository
public interface BankCreditLimitRepository extends CrudRepository<BankCreditLimit, Integer> {

	public BankCreditLimit findById(Integer id);
	
	
	
}
