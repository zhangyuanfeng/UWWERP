package com.bpt.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeAccount;
import com.bpt.entity.DerivativeTrust;
import com.bpt.repository.DerivativeTrustRepository;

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
