package com.bpt.service;

import java.math.BigDecimal;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;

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
import com.bpt.repository.DerivativeTrustDetailRepository;

@Service
public class DerivativeTrustDetailService {
	@Autowired
	private DerivativeTrustDetailRepository derivativeTrustDetailRepository;
	
	public DerivativeTrustDetail findLastTradeDateByTrust(Integer account){
		return derivativeTrustDetailRepository.findLastTradeDateByTrust(account);
	}
	
	public DerivativeTrustDetail findOneByTradeDateAndTrustAndTotalAmount(Date TradeDate, Integer account){
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String date = format.format(TradeDate);
		return derivativeTrustDetailRepository.findOneByTradeDateAndTrustAndTotalAmount(date, account);
	}
	
	public DerivativeTrustDetail findLastTradeDateLeverageByTrust(Integer account){
		return derivativeTrustDetailRepository.findLastTradeDateLeverageByTrust(account);
	}
	
	public DerivativeTrustDetail findOneByTradeDateAndTrustAndLeverage(Date TradeDate, Integer account){
		return derivativeTrustDetailRepository.findOneByTradeDateAndTrustAndLeverage(TradeDate, account);
	}
	
	public DerivativeTrustDetail findByTradeDateAndDerivativeTrust (Date tradeDate, DerivativeTrust derivativeTrust){
		return derivativeTrustDetailRepository.findByTradeDateAndDerivativeTrust(tradeDate, derivativeTrust);
	}
	
	public DerivativeTrustDetail findLastByTradeDateAndDerivativeTrust (Date tradeDate, DerivativeTrust derivativeTrust){
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String date = format.format(tradeDate);
		return derivativeTrustDetailRepository.findLastByTradeDateAndDerivativeTrust(derivativeTrust.getId(),date);
	}
	
	public BigDecimal findSumManageFeeByDateAndTrust(Date tradeDate, Integer account){
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
		String date = format.format(tradeDate);
		return derivativeTrustDetailRepository.findSumManageFeeByDateTrust(date,account);
	}
	
	public BigDecimal findSumManageFeeByTrust(Integer account){
		return derivativeTrustDetailRepository.findSumManageFeeByTrust(account);
	}
	
	public BigDecimal findSumTrustFeeByTrust(Integer account){
		return derivativeTrustDetailRepository.findSumTrustFeeByTrust(account);
	}
	

	public BigDecimal findSumOutsourcingFeeByTrust(Integer account){
		return derivativeTrustDetailRepository.findSumOutsourcingFeeByTrust(account);
	}
	
	public List<DerivativeTrustDetail> findByTradeDate(Date tradeDate){
		return derivativeTrustDetailRepository.findByTradeDate(tradeDate);
	}
	
	public List<DerivativeTrustDetail> findByDerivativeTrust(Date tradeDate, DerivativeTrust derivativeTrust){
		return derivativeTrustDetailRepository.findByDerivativeTrust(tradeDate, derivativeTrust);
	}
	
	public DerivativeTrustDetail save(DerivativeTrustDetail detail){
		return derivativeTrustDetailRepository.save(detail);
	}
	
	public Date findValidDateByTradeDateAndTrust(Date tradeDate, Integer account) {
		return derivativeTrustDetailRepository.findValidDateByTradeDateAndTrust(tradeDate, account);
	}
}
