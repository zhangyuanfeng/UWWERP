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
import com.bpt.util.ObjectUtils;

@Service
public class DerivativePositionService {

	@Autowired
	private DerivativePositionRepository derivativePositionRepository;

	final Logger logger = LoggerFactory.getLogger(DerivativePositionService.class);
	
	public DerivativePosition findById(int id) {
		return derivativePositionRepository.findById(id);
	}
	
	public DerivativePosition findByTradeDateAndAccountAndFutureType(Date tradeDate, DerivativeAccount account, Integer futureType){
		List<DerivativePosition> list = 
				derivativePositionRepository.findByTradeDateAndAccountAndFutureType(tradeDate, account, futureType);
		
		if (ObjectUtils.isEmpty(list))
			return null;
		
		return list.get(0);
	} 
	
	public List<DerivativePosition> findListByTradeDateAndAccountAndFutureType(Date tradeDate, DerivativeAccount account, Integer futureType){
		List<DerivativePosition> list = 
				derivativePositionRepository.findByTradeDateAndAccountAndFutureType(tradeDate, account, futureType);	
		return list;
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
		minCalendar.setTime(new Date());
		if(minCalendar.get(Calendar.DAY_OF_MONTH) > 10){
			minCalendar.add(Calendar.MONTH, 12);
		}
		
        Calendar maxCalendar = Calendar.getInstance();
        maxCalendar.setTime(minCalendar.getTime());
        maxCalendar.add(Calendar.MONTH, 12);
        List<String> list = new ArrayList<>();
		
        SimpleDateFormat sdf = new SimpleDateFormat("yy-MM");
        for (; minCalendar.compareTo(maxCalendar) <= 0; ) {
        	list.add(sdf.format(minCalendar.getTime())); 	
        	minCalendar.add(Calendar.MONTH, 1);
        }
        
        return list;
	}
	
	public List<String> getMonthList(Date date) {
		if (date == null)
			return getMonthList();
		
		Calendar minCalendar = Calendar.getInstance();
		minCalendar.setTime(date);
		if(minCalendar.get(Calendar.DAY_OF_MONTH) > 10){
			minCalendar.add(Calendar.MONTH, 1);
		}
		
        Calendar maxCalendar = Calendar.getInstance();
        maxCalendar.setTime(minCalendar.getTime());
        maxCalendar.add(Calendar.MONTH, 12);
        List<String> list = new ArrayList<>();
		
        SimpleDateFormat sdf = new SimpleDateFormat("yy-MM");
        for (; minCalendar.compareTo(maxCalendar) <= 0; ) {
        	list.add(sdf.format(minCalendar.getTime())); 	
        	minCalendar.add(Calendar.MONTH, 1);
        }
        
        return list;
	}
}
