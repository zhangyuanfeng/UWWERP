package com.bpt.service;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeBalance;
import com.bpt.entity.DerivativeTransaction;
import com.bpt.entity.DerivativeTrust;
import com.bpt.repository.DerivativeBalanceRepository;
import com.bpt.repository.DerivativeTransactionRepository;
import com.bpt.repository.DerivativeTrustRepository;
import com.bpt.util.ObjectUtils;
import com.constant.StringConstants;

@Service
public class DerivativeTrustService {

	@Autowired
	private DerivativeTrustRepository derivativeTrustRepository;

	final Logger logger = LoggerFactory.getLogger(DerivativeTrustService.class);
	
	public DerivativeTrust findById(int id) {
		return derivativeTrustRepository.findById(id);
	}
	
	public List<DerivativeTrust> findAll() {
		return derivativeTrustRepository.findAll();
	}
	
	public DerivativeTrust save(DerivativeTrust derivativeTrust) {
		return derivativeTrustRepository.save(derivativeTrust);
	}
	
	public List<DerivativeTrust> save(List<DerivativeTrust> derivativeTransactionList) {
		return (List<DerivativeTrust>) derivativeTrustRepository.save(derivativeTransactionList);
	}
	
	public DerivativeTrust findByDerivativeAccount(DerivativeAccount account){
		return derivativeTrustRepository.findByDerivativeAccount(account);
	}
	
	public DerivativeTrust findByTrustCode(String trustCode){
		return derivativeTrustRepository.findByTrustCode(trustCode);
	}
}
