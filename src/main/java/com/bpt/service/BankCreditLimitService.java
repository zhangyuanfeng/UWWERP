package com.bpt.service;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BankCreditLimit;
import com.bpt.repository.BankCreditLimitRepository;

@Service
public class BankCreditLimitService {

	@Autowired
	private BankCreditLimitRepository bankCreditLimitRepository;
	
	public BankCreditLimit findById(int id){
		return bankCreditLimitRepository.findById(id);
	}
	
	public BankCreditLimit save(BankCreditLimit bankCreditLimit){
		return bankCreditLimitRepository.save(bankCreditLimit);
	}
	
	public List<BankCreditLimit> findAll() {
		return (List<BankCreditLimit>) bankCreditLimitRepository.findAll();
	}
	
}
