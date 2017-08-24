package com.bpt.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeStockBalance;
import com.bpt.repository.DerivativeStockBalanceRepository;

@Service
public class DerivativeStockBalanceService {
	@Autowired
	private DerivativeStockBalanceRepository derivativeStockBalanceRepository;
	
	public DerivativeStockBalance save(DerivativeStockBalance stockBalance) {
		return (DerivativeStockBalance) derivativeStockBalanceRepository.save(stockBalance);
	}
}
