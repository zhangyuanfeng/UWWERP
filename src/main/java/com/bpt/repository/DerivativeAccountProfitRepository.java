package com.bpt.repository;

import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeAccountProfit;

@Repository
public interface DerivativeAccountProfitRepository extends CrudRepository<DerivativeAccountProfit, Integer> {

	public DerivativeAccountProfit findById(Integer id);
	
	public DerivativeAccountProfit findByDerivativeAccount(DerivativeAccount account);

	public List<DerivativeAccountProfit> findAll();
}
