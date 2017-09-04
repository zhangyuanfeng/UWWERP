package com.bpt.service;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeStockBalanceDetail;
import com.bpt.repository.DerivativeStockBalanceDetailRepository;
import com.bpt.util.ObjectUtils;

@Service
public class DerivativeStockBalanceDetailService {
	@Autowired
	private DerivativeStockBalanceDetailRepository derivativeStockBalanceDetailRepository;
	
	public List<DerivativeStockBalanceDetail> findByTradeDateAndAccount(Date tradeDate,DerivativeAccount account){
		return derivativeStockBalanceDetailRepository.findByTradeDateAndAccount(tradeDate, account);
	}
	
	public DerivativeStockBalanceDetail save(DerivativeStockBalanceDetail stockBalanceDetail) {
		if (stockBalanceDetail == null || stockBalanceDetail.getTradeDate() == null 
				|| stockBalanceDetail.getAccount() == null || stockBalanceDetail.getProduct() == null)
			return null;
		
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		
		DerivativeStockBalanceDetail tmp = derivativeStockBalanceDetailRepository.findByTradeDateAndAccountAndProduct(
				sdf.format(stockBalanceDetail.getTradeDate()), stockBalanceDetail.getAccount(), stockBalanceDetail.getProduct());
		
		if (tmp != null) {
			stockBalanceDetail.setId(tmp.getId());
		}
		
		return (DerivativeStockBalanceDetail) derivativeStockBalanceDetailRepository.save(stockBalanceDetail);
	}
	
	public List<DerivativeStockBalanceDetail> save(List<DerivativeStockBalanceDetail> stockBalanceDetailList) {
		if (ObjectUtils.isEmpty(stockBalanceDetailList))
			return stockBalanceDetailList;
		
		List<DerivativeStockBalanceDetail> list = new ArrayList<>();
		
		for (DerivativeStockBalanceDetail stockBalanceDetail : stockBalanceDetailList) {
			DerivativeStockBalanceDetail tmp = save(stockBalanceDetail);
			
			if (tmp != null) 
				list.add(tmp);
		}
		
		return list;
	}
}
