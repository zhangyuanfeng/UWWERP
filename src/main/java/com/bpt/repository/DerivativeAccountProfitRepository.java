package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeAccountProfit;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeTransaction;

@Repository
public interface DerivativeAccountProfitRepository extends CrudRepository<DerivativeAccountProfit, Integer> {

	public DerivativeAccountProfit findById(int id);
	
	public DerivativeAccountProfit findByDerivativeAccount(DerivativeAccount account);

	public List<DerivativeAccountProfit> findAll();
}
