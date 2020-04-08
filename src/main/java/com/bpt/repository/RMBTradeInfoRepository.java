package com.bpt.repository;


import java.util.Date;
import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.RMBTradeInfo;
import com.bpt.entity.RMBUSD;

@Repository
public interface RMBTradeInfoRepository extends CrudRepository<RMBTradeInfo, Integer> {

	public RMBTradeInfo findById(Integer id);
	
	public List<RMBTradeInfo> findAll();
	
	public RMBTradeInfo findByTradeDate(Date tradeDate);
}
