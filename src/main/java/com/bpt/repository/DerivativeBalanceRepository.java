package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeProduct;

@Repository
public interface DerivativeBalanceRepository extends CrudRepository<DerivativeBalance, Integer> {

	public DerivativeBalance findById(int id);
	
	public List<DerivativeBalance> findByAccount(DerivativeAccount account);
	
	public DerivativeBalance findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate);
	
	@Query(value="select * from derivative_balance t where t.account_id = ?1 and t.balance_amount is null order by tradeDate desc limit 1", nativeQuery = true)
	public DerivativeBalance findLatestByAccount(Integer accountId);
	
	@Query(value="select * from derivative_balance t where t.account_id = ?1 and t.balance_amount is null ", nativeQuery = true)
	public List<DerivativeBalance> findUnsetByAccount(Integer accountId);
	
	@Query(value="select * from derivative_balance t where t.account_id = ?1 and t.balance_amount is not null order by tradeDate desc limit 1", nativeQuery = true)
	public DerivativeBalance findLatestSetByAccount(Integer accountId);
	
	public List<DerivativeBalance> findAll();
}
