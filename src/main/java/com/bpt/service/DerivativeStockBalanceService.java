package com.bpt.service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeStockBalance;
import com.bpt.entity.DerivativeStockBalanceDetail;
import com.bpt.entity.DerivativeStockSettle;
import com.bpt.repository.DerivativeStockBalanceDetailRepository;
import com.bpt.repository.DerivativeStockBalanceRepository;
import com.bpt.repository.DerivativeStockSettleRepository;

@Service
public class DerivativeStockBalanceService {
	@Autowired
	private DerivativeStockBalanceRepository derivativeStockBalanceRepository;
	@Autowired
	private DerivativeStockBalanceDetailRepository derivativeStockBalanceDetailRepository;
	@Autowired
	private DerivativeStockSettleRepository derivativeStockSettleRepository;
	
	public DerivativeStockBalance findByLastTradeDateAndAccount(Integer account){
		return derivativeStockBalanceRepository.findByLastTradeDateAndAccount(account);
	}
	
	public DerivativeStockBalance findOneByTradeDateAndAccountAndRealProfitAmount(Date TradeDate, Integer account){
		return derivativeStockBalanceRepository.findOneByTradeDateAndAccountAndRealProfitAmount(TradeDate, account);
	}
	
	public DerivativeStockBalance findByTradeDateAndAccount(Date tradeDate, DerivativeAccount account){
		return derivativeStockBalanceRepository.findByTradeDateAndAccount(tradeDate, account);
	}
	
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
	
	public void SetDerivativeStockBalance(){
		List<DerivativeStockBalance> stockBalanceList = derivativeStockBalanceRepository.findByTradeDate(new Date());
		//SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		//SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
		for(DerivativeStockBalance stockBalance:stockBalanceList){	 
			 DerivativeStockBalance lastBalance = derivativeStockBalanceRepository.findByLastTradeDateAndAccount(stockBalance.getAccount().getId());
			 if(lastBalance!=null){
				 List<DerivativeStockBalanceDetail> todayList = 
					 derivativeStockBalanceDetailRepository.findByTradeDateAndAccount(stockBalance.getTradeDate(), stockBalance.getAccount());
			 
				 List<DerivativeStockBalanceDetail> lastList = 
					 derivativeStockBalanceDetailRepository.findByTradeDateAndAccount(lastBalance.getTradeDate(), stockBalance.getAccount());
				 
				 BigDecimal realProfit = lastBalance.getRealProfitAmount();
				 
				 for(DerivativeStockBalanceDetail lastDetail:lastList){
					 Boolean has = false;
					 
					 for(DerivativeStockBalanceDetail todayDetail:todayList){
						 if(lastDetail.getProduct().getProductCode().equalsIgnoreCase(todayDetail.getProduct().getProductCode())){
							 has = true;
							 break;
						 }
					 }
					 
					 if(has){
						 continue;
					 }else{
						 realProfit = realProfit.add(lastDetail.getProfitAmount());
						 DerivativeStockSettle newSettle = new DerivativeStockSettle();
						 newSettle.setAccount(lastDetail.getAccount());
						 newSettle.setSettleDate(new Date());
						 newSettle.setProduct(lastDetail.getProduct());
						 newSettle.setProfitAmount(lastDetail.getProfitAmount());
						 derivativeStockSettleRepository.save(newSettle);
					 }
				 }
				 
				 stockBalance.setRealProfitAmount(realProfit);
				 derivativeStockBalanceRepository.save(stockBalance);
			 }
		 }
		 
	}
	
	public void SetAccountDerivativeStockBalance(DerivativeAccount initaccount){
		DerivativeStockBalance stockBalance = derivativeStockBalanceRepository.findByTradeDateAndAccount(new Date(),initaccount);
		//SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		//SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
		if(stockBalance!=null){	 
			 DerivativeStockBalance lastBalance = derivativeStockBalanceRepository.findByLastTradeDateAndAccount(stockBalance.getAccount().getId());
			 if(lastBalance!=null){
				 List<DerivativeStockBalanceDetail> todayList = 
					 derivativeStockBalanceDetailRepository.findByTradeDateAndAccount(stockBalance.getTradeDate(), stockBalance.getAccount());
			 
				 List<DerivativeStockBalanceDetail> lastList = 
					 derivativeStockBalanceDetailRepository.findByTradeDateAndAccount(lastBalance.getTradeDate(), stockBalance.getAccount());
				 
				 BigDecimal realProfit = lastBalance.getRealProfitAmount();
				 
				 for(DerivativeStockBalanceDetail lastDetail:lastList){
					 Boolean has = false;
					 
					 for(DerivativeStockBalanceDetail todayDetail:todayList){
						 if(lastDetail.getProduct().getProductCode().equalsIgnoreCase(todayDetail.getProduct().getProductCode())){
							 has = true;
							 break;
						 }
					 }
					 
					 if(has){
						 continue;
					 }else{
						 realProfit = realProfit.add(lastDetail.getProfitAmount());
						 DerivativeStockSettle newSettle = new DerivativeStockSettle();
						 newSettle.setAccount(lastDetail.getAccount());
						 newSettle.setSettleDate(new Date());
						 newSettle.setProduct(lastDetail.getProduct());
						 newSettle.setProfitAmount(lastDetail.getProfitAmount());
						 derivativeStockSettleRepository.save(newSettle);
					 }
				 }
				 
				 stockBalance.setRealProfitAmount(realProfit);
				 derivativeStockBalanceRepository.save(stockBalance);
			 }
		 }
		 
	}
}
