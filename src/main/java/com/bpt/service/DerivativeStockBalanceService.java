package com.bpt.service;

import java.text.SimpleDateFormat;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeStockBalance;
import com.bpt.repository.DerivativeStockBalanceRepository;

@Service
public class DerivativeStockBalanceService {
	@Autowired
	private DerivativeStockBalanceRepository derivativeStockBalanceRepository;
	
	public DerivativeStockBalance save(DerivativeStockBalance stockBalance) {
		if (stockBalance == null || stockBalance.getTradeDate() == null || stockBalance.getAccount() == null)
			return null;
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		DerivativeStockBalance tmp = 
				derivativeStockBalanceRepository.findByTradeDateAndAccount(sdf.format(stockBalance.getTradeDate()), stockBalance.getAccount());
		
		if (tmp != null) {
			stockBalance.setId(tmp.getId());
		}
		
		return (DerivativeStockBalance) derivativeStockBalanceRepository.save(stockBalance);
	}
}
