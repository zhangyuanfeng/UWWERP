package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.DerivativeBalance;
import com.bpt.repository.DerivativeBalanceRepository;
import com.bpt.util.StringUtils;

@Service
public class DerivativeBalanceService {

	@Autowired
	private DerivativeBalanceRepository derivativeBalanceRepository;

	public DerivativeBalance findById(int id) {
		return derivativeBalanceRepository.findById(id);
	}
	
	public DerivativeBalance findByName(String accountName) {
		if (StringUtils.isEmpty(accountName)) {
			return null;
		}
		
		return derivativeBalanceRepository.findByName(accountName);
	}

	public DerivativeBalance save(DerivativeBalance derivativeBalance) {
		return derivativeBalanceRepository.save(derivativeBalance);
	}
	
	public void delete(DerivativeBalance derivativeBalance) {
		derivativeBalanceRepository.delete(derivativeBalance);
	}

	public List<DerivativeBalance> findAll() {
		return derivativeBalanceRepository.findAll();
	}
}
