package com.bpt.service;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BankCreditLimitAjust;
import com.bpt.repository.BankCreditLimitAjustRepository;

@Service
public class BankCreditLimitAjustService {

	@Autowired
	private BankCreditLimitAjustRepository bankCreditLimitAjustRepository;
	
	public BankCreditLimitAjust findById(int id){
		return bankCreditLimitAjustRepository.findById(id);
	}
	
	public BankCreditLimitAjust save(BankCreditLimitAjust bankCreditLimitAjust){
		return bankCreditLimitAjustRepository.save(bankCreditLimitAjust);
	}
	
	public List<BankCreditLimitAjust> findAll() {
		return (List<BankCreditLimitAjust>) bankCreditLimitAjustRepository.findAll();
	}
	
}
