package com.bpt.service;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Vector;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeAccountProfit;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativePosition;
import com.bpt.entity.DerivativeProduct;
import com.bpt.entity.DerivativeProductPrice;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.repository.DerivativeAccountProfitRepository;
import com.bpt.repository.DerivativeAccountRepository;
import com.bpt.repository.DerivativeBalanceRepository;
import com.bpt.repository.DerivativePositionRepository;
import com.bpt.repository.DerivativeProductPriceRepository;
import com.bpt.repository.DerivativeProductRepository;
import com.bpt.repository.DerivativeTransactionRepository;
import com.bpt.util.StringUtils;

@Service
public class DerivativeBalanceService {

	@Autowired
	private DerivativeAccountRepository derivativeAccountRepository;
	@Autowired
	private DerivativeProductRepository derivativeProductRepository;
	@Autowired
	private DerivativeProductPriceRepository derivativeProductPriceRepository;
	@Autowired
	private DerivativeBalanceRepository derivativeBalanceRepository;
	@Autowired
	private DerivativePositionRepository derivativePositionRepository;
	@Autowired
	private DerivativeTransactionRepository derivativeTransactionRepository;
	@Autowired
	private DerivativeAccountProfitRepository derivativeAccountProfitRepository;

	public DerivativeBalance findById(int id) {
		return derivativeBalanceRepository.findById(id);
	}
	
	public List<DerivativeBalance> findByAccount(DerivativeAccount account){
		return derivativeBalanceRepository.findByAccount(account);
	}
	
	public DerivativeBalance findByAccountAndTradeDate(DerivativeAccount account,Date tradeDate){
		return derivativeBalanceRepository.findByAccountAndTradeDate(account, tradeDate);
	}

	public DerivativeBalance save(DerivativeBalance derivativeBalance) {
		return derivativeBalanceRepository.save(derivativeBalance);
	}
	
	public List<DerivativeBalance> save(List<DerivativeBalance> derivativeBalanceList) {
		return (List<DerivativeBalance>) derivativeBalanceRepository.save(derivativeBalanceList);
	}


	public List<DerivativeBalance> findAll() {
		return derivativeBalanceRepository.findAll();
	}
	
	public void dailyBalance(){
		List<DerivativeAccount> accounts = derivativeAccountRepository.findAllActive();
		
		for(DerivativeAccount account:accounts){
			List<DerivativeBalance> balanceList = derivativeBalanceRepository.findUnsetByAccount(account.getId());
			for(DerivativeBalance balance:balanceList){
				DerivativeBalance lastbalance = derivativeBalanceRepository.findLatestSetByAccount(account.getId());
				BigDecimal realAmount; 
				Date currentDate = balance.getTradeDate();
				Date lastDate;
				if(lastbalance!=null){
					realAmount = lastbalance.getRealizedAmount();
					lastDate = lastbalance.getTradeDate();
				}else{
					lastDate = derivativeTransactionRepository.findAccountFristTrade(account);
					DerivativeAccountProfit accountProfit = derivativeAccountProfitRepository.findByDerivativeAccount(account);
					if(accountProfit!=null&&accountProfit.getInitalAmount()!=null){
						realAmount = accountProfit.getInitalAmount();
					}else{
						realAmount = new BigDecimal("0");
					}
				}
				
				if(lastDate==null||currentDate==null){
					break;
				}
				
				List<DerivativePosition> positionList = derivativePositionRepository.findByAccountAndTradeDate(account, lastDate);
					
				List<DerivativeTransaction> transactionList = derivativeTransactionRepository.findByAccountAndTradeDateDuration(account, currentDate, lastDate);
					
				for(DerivativeTransaction transaction: transactionList){
					Boolean has = false;
					for(DerivativePosition position : positionList){
						if(position.getProduct().getId()==transaction.getProduct().getId()){
							if(transaction.getTradeType().getId() == 379){
								realAmount = realAmount.subtract(transaction.getPrice().multiply(new BigDecimal(transaction.getLot())));
								position.setLot(position.getLot()+transaction.getLot());
							}else{
								realAmount = realAmount.add(transaction.getPrice().multiply(new BigDecimal(transaction.getLot())));
								position.setLot(position.getLot()-transaction.getLot());
							}
							has = true;
							break;
						}
					}
					if(!has){
						DerivativePosition newPosition = new DerivativePosition();
						newPosition.setAccount(account);
						newPosition.setTradeDate(currentDate);
						newPosition.setProduct(transaction.getProduct());
						if(transaction.getTradeType().getId() == 379){
							realAmount = realAmount.subtract(transaction.getPrice().multiply(new BigDecimal(transaction.getLot())));
							newPosition.setLot(0+transaction.getLot());
						}else{
							realAmount = realAmount.add(transaction.getPrice().multiply(new BigDecimal(transaction.getLot())));
							newPosition.setLot(0-transaction.getLot());
						}
						positionList.add(newPosition);
					}		
				}
					
				BigDecimal unRealAmount = new BigDecimal("0");
				List<DerivativePosition> newpositions = new Vector();
				for(DerivativePosition position : positionList){
						if(position.getLot()==0){
							continue;
					}
					DerivativePosition newposition = new DerivativePosition();
					newposition.setTradeDate(currentDate);
					newposition.setAccount(account);
					newposition.setLot(position.getLot());
					newposition.setProduct(position.getProduct());
						
					DerivativeProductPrice price = derivativeProductPriceRepository.findByProductAndTradeDate(newposition.getProduct(), currentDate);
					unRealAmount = unRealAmount.add(price.getClosePrice().multiply(new BigDecimal(newposition.getLot())));
				}
					
				balance.setUnrealizedAmount(unRealAmount);
				balance.setRealizedAmount(realAmount.subtract(balance.getTradeCost()));
				balance.setBalanceAmount(balance.getRealizedAmount().add(balance.getUnrealizedAmount()));
					
				derivativeBalanceRepository.save(balance);
				derivativePositionRepository.save(newpositions);
			}
		}
	}
}
