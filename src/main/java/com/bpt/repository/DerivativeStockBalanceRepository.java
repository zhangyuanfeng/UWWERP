package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeStockBalance;

@Repository
public interface DerivativeStockBalanceRepository extends CrudRepository<DerivativeStockBalance, Integer> {

	@Query("SELECT p FROM DerivativeStockBalance p where DATE_FORMAT(p.tradeDate, '%Y-%m-%d') = ?1 AND p.account = ?2")
	public DerivativeStockBalance findByTradeDateAndAccount(String tradeDate, DerivativeAccount account);
	
	@Query("SELECT p FROM DerivativeStockBalance p where p.tradeDate = ?1 AND p.account = ?2")
	public DerivativeStockBalance findByTradeDateAndAccount(Date tradeDate, DerivativeAccount account);
	
	@Query(value="SELECT * FROM derivative_stock_balance p where p.account_id = ?1 and real_profit_amount is not null order by trade_date desc limit 1", nativeQuery = true)
	public DerivativeStockBalance findByLastTradeDateAndAccount(Integer account);
	
	@Query(value="SELECT * FROM derivative_stock_balance p where p.trade_date = ?1 and p.account_id = ?2 and real_profit_amount is not null order by trade_date desc limit 1", nativeQuery = true)
	public DerivativeStockBalance findOneByTradeDateAndAccountAndRealProfitAmount(Date TradeDate, Integer account);
	
	public List<DerivativeStockBalance> findByTradeDate(Date tradeDate);
}
