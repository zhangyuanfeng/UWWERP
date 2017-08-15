package com.bpt.service;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.repository.DerivativeBalanceRepository;
import com.bpt.repository.DerivativeTransactionRepository;
import com.bpt.util.ObjectUtils;

@Service
public class DerivativeTransactionService {

	@Autowired
	private DerivativeTransactionRepository derivativeTransactionRepository;
	@Autowired
	private DerivativeBalanceRepository derivativeBalanceRepository;

	public DerivativeTransaction findById(int id) {
		return derivativeTransactionRepository.findById(id);
	}
	
	public DerivativeTransaction save(DerivativeTransaction derivativeTransaction) {
		return derivativeTransactionRepository.save(derivativeTransaction);
	}
	
	public List<DerivativeTransaction> save(List<DerivativeTransaction> derivativeTransactionList) {
		return (List<DerivativeTransaction>) derivativeTransactionRepository.save(derivativeTransactionList);
	}
	
	public List<DerivativeTransaction> save(DerivativeBalance derivativeBalance, List<DerivativeTransaction> derivativeTransactionList) {
		if (derivativeBalance == null 
				|| derivativeBalance.getDerivativeAccount() == null || derivativeBalance.getDerivativeAccount().getId() == null
				|| ObjectUtils.isEmpty(derivativeTransactionList))
			return null;
		
		DerivativeAccount derivativeAccount = derivativeBalance.getDerivativeAccount();
		
		DerivativeBalance tmp = derivativeBalanceRepository.findByDerivativeAccount(derivativeAccount);
		
		if (tmp == null) {
			derivativeBalanceRepository.save(derivativeBalance);
		} else {
			tmp.setTradeDate(derivativeBalance.getTradeDate());
			tmp.setDerivativeAccount(derivativeAccount);
			tmp.setDepositAmount(derivativeBalance.getDepositAmount());
			tmp.setTradeCost(derivativeBalance.getTradeCost());
			
			derivativeBalanceRepository.save(tmp);
		}
		
		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat toDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		ParsePosition pos = new ParsePosition(0);
		
		for (DerivativeTransaction derivativeTransaction : derivativeTransactionList) {
			derivativeTransaction.setDerivativeAccount(derivativeAccount);
			
			String tradeDate = dateFormat.format(derivativeBalance.getTradeDate()) + " " 
			+ derivativeTransaction.getFormatTime();
			
			derivativeTransaction.setTradeDate(toDate.parse(tradeDate, pos));
		}
		
		return (List<DerivativeTransaction>) derivativeTransactionRepository.save(derivativeTransactionList);
	}

	public void delete(DerivativeTransaction derivativeTransaction) {
		derivativeTransactionRepository.delete(derivativeTransaction);
	}

	public List<DerivativeTransaction> findAll() {
		return derivativeTransactionRepository.findAll();
	}
}
