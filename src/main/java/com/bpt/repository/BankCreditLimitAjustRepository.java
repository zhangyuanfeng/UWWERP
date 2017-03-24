package com.bpt.repository;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BankCreditLimitAjust;

@Repository
public interface BankCreditLimitAjustRepository extends CrudRepository<BankCreditLimitAjust, Integer> {

	public BankCreditLimitAjust findById(Integer id);
	
	
	
}
