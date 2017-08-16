package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeTransaction;

@Repository
public interface DerivativeTransactionRepository extends CrudRepository<DerivativeTransaction, Integer> {

	public DerivativeTransaction findById(int id);
	
	public List<DerivativeTransaction> findByDerivativeAccountAndTradeDate(DerivativeAccount account,Date tradeDate);
	
	@Query("select Min(t.tradeDate) from DerivativeTransaction t where t.derivativeAccount = ?1")
	public Date findAccountFristTrade(DerivativeAccount account);
	
	@Query("select t from DerivativeTransaction t where t.derivativeAccount = ?1 AND t.tradeDate >= ?2 AND t.tradeDate < ?3 order by t.tradeDate ")
	public List<DerivativeTransaction> findByAccountAndTradeDateDuration(DerivativeAccount account,Date tradeStartDate,Date tradeEndDate);
	
	public List<DerivativeTransaction> findAll();
}
