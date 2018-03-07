package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeTransaction;

@Repository
public interface DerivativeTransactionRepository extends CrudRepository<DerivativeTransaction, Integer> {

	public DerivativeTransaction findById(Integer id);
	
	public List<DerivativeTransaction> findByDerivativeAccountAndTradeDate(DerivativeAccount account, Date tradeDate);
	
	@Query("select Min(t.tradeDate) from DerivativeTransaction t where t.derivativeAccount = ?1")
	public Date findAccountFristTrade(DerivativeAccount account);
	
	@Query("select t from DerivativeTransaction t where t.derivativeAccount = ?1 AND t.tradeDate >= ?2 AND t.tradeDate < ?3 order by t.tradeDate ")
	public List<DerivativeTransaction> findByAccountAndTradeDateDuration(DerivativeAccount account,Date tradeStartDate,Date tradeEndDate);
	
	@Query("select t from DerivativeTransaction t where t.derivativeAccount = ?1 AND t.product = ?2 AND t.tradeDate >= ?3 AND t.tradeDate <= ?4 order by t.tradeDate ")
	public List<DerivativeTransaction> findByAccountAndProductAndStartTradeDate(DerivativeAccount account, DerivativeProduct product, Date tradeStartDate,Date tradeEndDate);
	
	@Query("select t from DerivativeTransaction t where t.derivativeAccount = ?1 AND t.product = ?2 AND t.tradeDate <= ?3 order by t.tradeDate ")
	public List<DerivativeTransaction> findByAccountAndProductAndEndTradeDate(DerivativeAccount account, DerivativeProduct product, Date tradeStartDate);
	
	
	public List<DerivativeTransaction> findByDerivativeAccountAndProduct(DerivativeAccount account, DerivativeProduct product);
	
	public List<DerivativeTransaction> findAll();
}
