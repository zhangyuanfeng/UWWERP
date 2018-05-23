package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeFutureGroupBalance;
import com.bpt.entity.Item;
import com.bpt.repository.DerivativeFutureGroupBalanceRepository;
import com.bpt.util.ObjectUtils;

@Service
public class DerivativeFutureGroupBalanceService {
	@Autowired
	private DerivativeFutureGroupBalanceRepository derivativeFutureGroupBalanceRepository;
	
	public DerivativeFutureGroupBalance findByAccountAndTradeDateAndFutureGroup(DerivativeAccount account,Date tradeDate, Item futureGroup){
		return derivativeFutureGroupBalanceRepository.findByAccountAndTradeDateAndFutureGroup(account,tradeDate, futureGroup);
	}
	
	public DerivativeFutureGroupBalance findLastTradeDateByAccountAndFutureGroup(Integer account, Integer futureGroup){
		return derivativeFutureGroupBalanceRepository.findLastTradeDateByAccountAndFutureGroup(account, futureGroup);
	}
	
	public DerivativeFutureGroupBalance findOneByTradeDateByAccountAndFutureGroup(Date tradeDate, Integer account, Integer futureGroup){
		return derivativeFutureGroupBalanceRepository.findOneByTradeDateByAccountAndFutureGroup(tradeDate, account, futureGroup);
	}
	
	public List<DerivativeFutureGroupBalance> findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate){
		return derivativeFutureGroupBalanceRepository.findByAccountAndTradeDate(account, tradeDate);
	}
	
	public DerivativeFutureGroupBalance save(DerivativeFutureGroupBalance FutureGroupBalance) {
		if (FutureGroupBalance == null || FutureGroupBalance.getTradeDate() == null 
				|| FutureGroupBalance.getFutureGroup() == null)
			return null;
		
		DerivativeFutureGroupBalance tmp = derivativeFutureGroupBalanceRepository.findByAccountAndTradeDateAndFutureGroup(FutureGroupBalance.getAccount(),
				FutureGroupBalance.getTradeDate(), FutureGroupBalance.getFutureGroup());
		
		if (tmp != null) {
			FutureGroupBalance.setId(tmp.getId());
		}
		
		return (DerivativeFutureGroupBalance) derivativeFutureGroupBalanceRepository.save(FutureGroupBalance);
	}
	
	
	
	public List<DerivativeFutureGroupBalance> save(List<DerivativeFutureGroupBalance> FutureGroupBalanceList) {
		if (ObjectUtils.isEmpty(FutureGroupBalanceList))
			return FutureGroupBalanceList;
		
		List<DerivativeFutureGroupBalance> list = new ArrayList<>();
		
		for (DerivativeFutureGroupBalance FutureGroupBalance : FutureGroupBalanceList) {
			DerivativeFutureGroupBalance tmp = save(FutureGroupBalance);
			
			if (tmp != null) 
				list.add(tmp);
		}
		
		return list;
	}
}
