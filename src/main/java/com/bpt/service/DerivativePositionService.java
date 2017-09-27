package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativePosition;
import com.bpt.repository.DerivativePositionRepository;

@Service
public class DerivativePositionService {

	@Autowired
	private DerivativePositionRepository derivativePositionRepository;

	final Logger logger = LoggerFactory.getLogger(DerivativePositionService.class);
	
	public DerivativePosition findById(int id) {
		return derivativePositionRepository.findById(id);
	}
	
	public  List<DerivativePosition> findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate) {
		return derivativePositionRepository.findByAccountAndTradeDate(account, tradeDate);
	}
	
	public  List<DerivativePosition> findByAccountAndProductFutureGroup(DerivativeAccount account, Integer future_type) {
		return derivativePositionRepository.findByAccountAndProductFutureGroup(account, future_type);
	}
	
	public List<DerivativePosition> findByAccountAndTradeDateAndFutureType(DerivativeAccount account,Date tradeDate,Integer futureType){
		return derivativePositionRepository.findByAccountAndTradeDateAndProductFutureGroup(account, tradeDate, futureType);
	}
	
	public List<DerivativePosition> findProductGroupByAccountAndTradeDate(DerivativeAccount account,Date tradeDate){
		return derivativePositionRepository.findDistinctProductFutureGroupByAccountAndTradeDate(account, tradeDate);
	}
	
	public  List<DerivativePosition> findByTradeDate(Date tradeDate) {
		return derivativePositionRepository.findByTradeDate(tradeDate);
	}
	
	public List<DerivativePosition> findAll() {
		return derivativePositionRepository.findAll();
	}
	
	public List<String> getMonthList() {
		Calendar minCalendar = Calendar.getInstance();
		minCalendar.setTime(derivativePositionRepository.getMinTradeDate());
		
        Calendar maxCalendar = Calendar.getInstance();
        maxCalendar.setTime(derivativePositionRepository.getMaxTradeDate());
        
        List<String> list = new ArrayList<>();
        
        Calendar calendar = Calendar.getInstance();
        calendar.setTime(derivativePositionRepository.getMinTradeDate());
		
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月");
        for (; calendar.compareTo(maxCalendar) != 1; ) {
        	list.add(sdf.format(calendar.getTime()));
        	
        	calendar.add(Calendar.MONTH, 1);
        }
        
        return list;
	}
}
