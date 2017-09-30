package com.bpt.service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.entity.DerivativeStockBalance;
import com.bpt.entity.DerivativeStockBalanceDetail;
import com.bpt.entity.DerivativeStockSettle;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.entity.DerivativeTrust;
import com.bpt.entity.DerivativeTrustDetail;
import com.bpt.repository.DerivativeStockBalanceDetailRepository;
import com.bpt.repository.DerivativeStockBalanceRepository;
import com.bpt.repository.DerivativeStockSettleRepository;
import com.bpt.repository.DerivativeTransactionRepository;

@Service
public class DerivativeStockBalanceService {
	@Autowired
	private DerivativeStockBalanceRepository derivativeStockBalanceRepository;
	@Autowired
	private DerivativeStockBalanceDetailRepository derivativeStockBalanceDetailRepository;
	@Autowired
	private DerivativeStockSettleRepository derivativeStockSettleRepository;
	@Autowired
	private DerivativeTransactionRepository derivativeTransactionRepository;
	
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
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		SimpleDateFormat sdfDate = new SimpleDateFormat("yyyy-MM-dd");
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
						 DerivativeStockSettle settle = 
								 derivativeStockSettleRepository.findLastTradeDateByProductAndAccount(lastDetail.getAccount().getId(), lastDetail.getProduct().getId());
						 List<DerivativeTransaction> tranList;
						 if(settle!=null){
							String startTime = sdfDate.format(settle.getSettleDate());
							Date lastDateEnd = new Date(settle.getSettleDate().getTime() + 24*60*60*1000);
							Date currentEnd = new Date();
							try {
								lastDateEnd = sdf.parse(startTime.trim()+" 15:59:59");
								currentEnd = sdf.parse(sdfDate.format(new Date()).trim()+" 15:59:59");
							} catch (ParseException e) {
								e.printStackTrace();
							}
							tranList = derivativeTransactionRepository.findByAccountAndProductAndStartTradeDate(lastDetail.getAccount(),lastDetail.getProduct(),lastDateEnd,currentEnd);
						 }else{
							tranList =  derivativeTransactionRepository.findByDerivativeAccountAndProduct(lastDetail.getAccount(), lastDetail.getProduct());
						 }
						 
						 BigDecimal profit = new BigDecimal("0");
						 for(DerivativeTransaction tran:tranList){
							 if(tran.getTradeType().getId() == 379){
								 profit = profit.subtract(tran.getPrice().multiply(new BigDecimal(tran.getProduct().getLotVolume())).multiply(new BigDecimal(tran.getLot())));
							 }else{
								 profit = profit.add(tran.getPrice().multiply(new BigDecimal(tran.getProduct().getLotVolume())).multiply(new BigDecimal(tran.getLot())));
							 }
						 }
						 realProfit = realProfit.add(profit);
						 DerivativeStockSettle newSettle = new DerivativeStockSettle();
						 newSettle.setAccount(lastDetail.getAccount());
						 newSettle.setSettleDate(new Date());
						 newSettle.setProduct(lastDetail.getProduct());
						 newSettle.setProfitAmount(profit);
						 derivativeStockSettleRepository.save(newSettle);
					 }
				 }
				 
				 stockBalance.setRealProfitAmount(realProfit);
				 derivativeStockBalanceRepository.save(stockBalance);
			 }
		 }
		 
	}
}
