package com.bpt.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.TradeRecord;


@Repository
public interface TradeRecordRepository extends CrudRepository<TradeRecord, Integer>{

	public TradeRecord findById(Integer id);
	
	public List<TradeRecord> findByTradeDate(Date tradeDate);
	
	public List<TradeRecord> findByTradeType(Item tradeType);
	
	public List<TradeRecord> findByComment(String comment);
}
