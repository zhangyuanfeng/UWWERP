package com.bpt.repository;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProduct;

@Repository
public interface DerivativePositionRepository extends CrudRepository<DerivativePosition, Integer> {

	public DerivativePosition findById(int id);
	
	public List<DerivativePosition> findByAccount(DerivativeAccount account);
	
	public List<DerivativePosition> findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate);
	
	//@Query("select d from DerivativePosition d from d.Account = ?1 and d.TradeDate = ?2 and d.Product.FutureGroup = ?3 ")
	public List<DerivativePosition> findByAccountAndTradeDateAndProductFutureGroup(DerivativeAccount account,Date tradeDate,Integer futureType);
	
	//@Query("select distince d.Product.FutureGroup from DerivativePosition d from d.Account = ?1 and d.TradeDate = ?2 ")
	public List<DerivativePosition> findDistinctProductFutureGroupByAccountAndTradeDate(DerivativeAccount account,Date tradeDate);
	
	public DerivativePosition findByAccountAndTradeDateAndProduct(DerivativeAccount account,Date tradeDate,DerivativeProduct product);
	
	public List<DerivativePosition> findByTradeDate(Date tradeDate);
	
	public List<DerivativePosition> findAll();
}
