package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.CompanyTeam;
import com.bpt.entity.DerivativeAccount;
import com.bpt.repository.DerivativeAccountRepository;
import com.bpt.util.StringUtils;

@Service
public class DerivativeAccountService {

	@Autowired
	private DerivativeAccountRepository derivativeAccountRepository;

	public DerivativeAccount findById(int id) {
		return derivativeAccountRepository.findById(id);
	}
	
	public DerivativeAccount findByName(String accountName) {
		if (StringUtils.isEmpty(accountName)) {
			return null;
		}
		
		return derivativeAccountRepository.findByName(accountName);
	}
	
	public DerivativeAccount findByTeam(CompanyTeam team){
		return derivativeAccountRepository.findByTeam(team);
	}

	public DerivativeAccount save(DerivativeAccount derivativeAccount) {
		return derivativeAccountRepository.save(derivativeAccount);
	}
	
	public List<DerivativeAccount> save(List<DerivativeAccount> derivativeAccountList) {
		return (List<DerivativeAccount>) derivativeAccountRepository.save(derivativeAccountList);
	}

	public void delete(DerivativeAccount derivativeAccount) {
		derivativeAccountRepository.delete(derivativeAccount);
	}

	public List<DerivativeAccount> findAll() {
		return derivativeAccountRepository.findAll();
	}
}
