package com.bpt.service;

import java.text.ParseException;
import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.activiti.delegate.ContractRemindServiceDelegate;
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

	final Logger logger = LoggerFactory.getLogger(DerivativeTransactionService.class);
	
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
				|| derivativeBalance.getAccount() == null || derivativeBalance.getAccount().getId() == null
				|| ObjectUtils.isEmpty(derivativeTransactionList))
			return null;
		
		DerivativeAccount derivativeAccount = derivativeBalance.getAccount();
		
		derivativeBalanceRepository.save(derivativeBalance);

		SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat toDate = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		
		for (DerivativeTransaction derivativeTransaction : derivativeTransactionList) {
			derivativeTransaction.setDerivativeAccount(derivativeAccount);
			
			String tradeDate = dateFormat.format(derivativeBalance.getTradeDate()) + " " 
			+ derivativeTransaction.getFormatTime();
			
			try {
				derivativeTransaction.setTradeDate(toDate.parse(tradeDate));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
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
