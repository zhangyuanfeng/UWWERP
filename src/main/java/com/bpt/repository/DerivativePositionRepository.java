package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProduct;

@Repository
public interface DerivativePositionRepository extends CrudRepository<DerivativePosition, Integer> {

	public DerivativePosition findById(Integer id);
	
	public List<DerivativePosition> findByAccount(DerivativeAccount account);
	
	public List<DerivativePosition> findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate);
	
	@Query("select d from DerivativePosition d where d.account = ?1 and d.product.futureGroup = ?2 order by d.tradeDate desc, d.product.productCode desc")
	public List<DerivativePosition> findByAccountAndProductFutureGroup(DerivativeAccount account, Integer futureType);
	
	//@Query("select d from DerivativePosition d where d.Account = ?1 and d.TradeDate = ?2 and d.Product.FutureGroup = ?3 ")
	public List<DerivativePosition> findByAccountAndTradeDateAndProductFutureGroup(DerivativeAccount account,Date tradeDate,Integer futureType);
	
	//@Query("select distince d.Product.FutureGroup from DerivativePosition d where d.Account = ?1 and d.TradeDate = ?2 ")
	public List<DerivativePosition> findDistinctProductFutureGroupByAccountAndTradeDate(DerivativeAccount account,Date tradeDate);
	
	public DerivativePosition findByAccountAndTradeDateAndProduct(DerivativeAccount account,Date tradeDate,DerivativeProduct product);
	
	public List<DerivativePosition> findByTradeDate(Date tradeDate);
	
	public List<DerivativePosition> findAll();
	
	@Query("select d from DerivativePosition d where d.tradeDate = ?1 and d.account = ?2 and d.product.futureGroup = ?3 order by d.tradeDate desc, d.product.productCode desc")
	public List<DerivativePosition> findByTradeDateAndAccountAndFutureType(Date tradeDate, DerivativeAccount account, Integer futureType);
}
