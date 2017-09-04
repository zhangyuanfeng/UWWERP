package com.bpt.service;

import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.repository.DerivativeBalanceRepository;
import com.bpt.repository.DerivativePositionRepository;
import com.bpt.repository.DerivativeTransactionRepository;
import com.bpt.util.ObjectUtils;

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
	
	public  List<DerivativePosition> findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate,Integer future_type) {
		return derivativePositionRepository.findByAccountAndTradeDate(account, tradeDate);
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
}
