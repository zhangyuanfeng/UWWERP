package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeFutureGroupBalance;
import com.bpt.entity.Item;

@Repository
public interface DerivativeFutureGroupBalanceRepository extends CrudRepository<DerivativeFutureGroupBalance, Integer> {

	@Query("SELECT p FROM DerivativeFutureGroupBalance p where DATE_FORMAT(p.tradeDate, '%Y-%m-%d') = ?1 AND p.futureGroup = ?2")
	public DerivativeFutureGroupBalance findByTradeDateAndFutureGroup(String tradeDate, Item futureGroup);
	
	@Query("SELECT p FROM DerivativeFutureGroupBalance p where p.account = ?1 AND p.tradeDate = ?2 AND p.futureGroup = ?3")
	public DerivativeFutureGroupBalance findByAccountAndTradeDateAndFutureGroup(DerivativeAccount account,Date tradeDate, Item futureGroup);
	
	public List<DerivativeFutureGroupBalance> findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate);
	
	public List<DerivativeFutureGroupBalance> findByTradeDate(Date tradeDate);
	
	@Query(value="SELECT * FROM derivative_future_group_balance p where p.account_id = ?1 and p.future_group = ?2 and p.total_gross_profit is not null order by p.trade_date desc limit 1", nativeQuery = true)
	public DerivativeFutureGroupBalance findLastTradeDateByAccountAndFutureGroup(Integer account, Integer futureGroup);

	@Query(value="SELECT * FROM derivative_future_group_balance p where p.trade_date <= ?1 and p.account_id = ?2 and p.future_group = ?3 and p.total_gross_profit is not null order by p.trade_date desc limit 1", nativeQuery = true)
	public DerivativeFutureGroupBalance findOneByTradeDateByAccountAndFutureGroup(Date tradeDate, Integer account, Integer futureGroup);
}
