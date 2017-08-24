package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeStockBalanceDetail;
import com.bpt.repository.DerivativeStockBalanceDetailRepository;

@Service
public class DerivativeStockBalanceDetailService {
	@Autowired
	private DerivativeStockBalanceDetailRepository derivativeStockBalanceDetailRepository;
	
	public DerivativeStockBalanceDetail save(DerivativeStockBalanceDetail stockBalanceDetail) {
		return (DerivativeStockBalanceDetail) derivativeStockBalanceDetailRepository.save(stockBalanceDetail);
	}
	
	public List<DerivativeStockBalanceDetail> save(List<DerivativeStockBalanceDetail> stockBalanceDetailList) {
		return (List<DerivativeStockBalanceDetail>) derivativeStockBalanceDetailRepository.save(stockBalanceDetailList);
	}
}
