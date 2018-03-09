package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;

@Repository
public interface DerivativeBalanceRepository extends CrudRepository<DerivativeBalance, Integer> {

	public DerivativeBalance findById(Integer id);
	
	public List<DerivativeBalance> findByAccount(DerivativeAccount account);
	
	public DerivativeBalance findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate);
	
	@Query(value="select * from derivative_balance t where t.account_id = ?1 and t.balance_amount is not null order by tradeDate desc limit 1", nativeQuery = true)
	public DerivativeBalance findLatestByAccount(Integer accountId);
	
	@Query(value="select * from derivative_balance t where t.tradedate = ?1 and t.account_id = ?2 and t.balance_amount is not null order by tradeDate desc limit 1", nativeQuery = true)
	public DerivativeBalance findOneByTradeDateAndAccountAndBalanceAmount(Date tradeDate, Integer accountId);
	
	@Query(value="select * from derivative_balance t where t.account_id = ?1 and t.balance_amount is not null ", nativeQuery = true)
	public List<DerivativeBalance> findUnsetByAccount(Integer accountId);
	
	@Query(value="select * from derivative_balance t where t.account_id = ?1 and t.balance_amount is not null order by tradeDate desc limit 1", nativeQuery = true)
	public DerivativeBalance findLatestSetByAccount(Integer accountId);
	
	public List<DerivativeBalance> findAll();
}
