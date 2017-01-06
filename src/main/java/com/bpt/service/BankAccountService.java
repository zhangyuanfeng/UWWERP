package com.bpt.service;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Service;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Contract;
import com.bpt.entity.Item;
import com.bpt.entity.ItemGroup;
import com.bpt.repository.BankAccountRepository;
import com.bpt.repository.CompanyRepository;
import com.bpt.repository.ContractRepository;
import com.bpt.repository.ItemRepository;

@Service
public class BankAccountService {

	@Autowired
	private BankAccountRepository bankAccountRepository;


	public  BankAccount findById(int id) {
		return bankAccountRepository.findById(id);
	}

	public List<BankAccount> findByCompany(Company company){
		return bankAccountRepository.findByCompany(company);
	}
	
	public List<BankAccount> findByCompanyAndBank(Company company,Company bank){
		return bankAccountRepository.findByCompanyAndBank(company, bank);
	}
	
	public List<Company> findCompanyBank(Company company){
		return bankAccountRepository.findCompanyBank(company);
	}
}
