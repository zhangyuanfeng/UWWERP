package com.bpt.service;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.ActivityControl;
import com.bpt.entity.CompanyTeam;
import com.bpt.entity.Item;
import com.bpt.entity.TradeRecord;
import com.bpt.repository.ActivityControlRepository;
import com.bpt.repository.TradeRecordRepository;

@Service
public class TradeRecordService {

	@Autowired
	private TradeRecordRepository tradeRecordRepository;

	public TradeRecord findById(Integer id) {
		return tradeRecordRepository.findById(id);

	}

	public List<TradeRecord> findByTradeDate(Date tradeDate){
		return tradeRecordRepository.findByTradeDate(tradeDate);
	}
	
	public List<TradeRecord> findByTradeType(Item tradeType){
		return tradeRecordRepository.findByTradeType(tradeType);
	}

	public List<TradeRecord> findAll() {
		return (List<TradeRecord>) tradeRecordRepository.findAll();
	}
	
	public TradeRecord save(TradeRecord tradeRecord){
		return tradeRecordRepository.save(tradeRecord);
	}
	
	public void delete(TradeRecord tradeRecord){
		tradeRecordRepository.delete(tradeRecord);
	}
	
	public List<TradeRecord> findByComment(String comment){
		return tradeRecordRepository.findByComment(comment);
	}

}
