package com.bpt.repository;


import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.Contractresource;
import com.bpt.entity.RMBTradeInfo;
import com.bpt.entity.RMBUSD;

@Repository
public interface RMBTradeInfoRepository extends CrudRepository<RMBTradeInfo, Integer> {

	public RMBTradeInfo findById(Integer id);
	
	public List<RMBTradeInfo> findAll();
	
	public List<RMBTradeInfo> findByTradeDate(Date tradeDate);
	
	public RMBTradeInfo findByResourceAndTradeDateAndBuyerAndPortAndPrice(Contractresource resource,Date tradeDate,String buyer,String port,BigDecimal price);
}
