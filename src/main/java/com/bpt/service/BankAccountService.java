package com.bpt.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Item;
import com.bpt.repository.BankAccountRepository;

@Service
public class BankAccountService {

	@Autowired
	private BankAccountRepository bankAccountRepository;

	public BankAccount findById(int id) {
		return bankAccountRepository.findById(id);
	}

	public List<BankAccount> findByCompany(Company company) {
		return bankAccountRepository.findByCompany(company);
	}

	public List<BankAccount> findByCompanyAndBank(Company company, Company bank) {
		return bankAccountRepository.findByCompanyAndBank(company, bank);
	}

	public List<BankAccount> findByCompanyAndBankAndAccountType(Company company, Company bank, Item accountType){
		return bankAccountRepository.findByCompanyAndBankAndAccountType(company, bank, accountType);
	}
	
	public List<BankAccount> findByCompanyAndBankAndAccountCcyType(Company company, Company bank, Item accountCcyType){
		return bankAccountRepository.findByCompanyAndBankAndAccountCcyType(company, bank, accountCcyType);
	}
	
	public List<BankAccount> findByCompanyAndBankAndAccountCcyTypeAndAccountType(Company company, Company bank, Item accountCcyType , Item accountType){
		return bankAccountRepository.findByCompanyAndBankAndAccountCcyTypeAndAccountType(company, bank, accountCcyType, accountType);
	}
	
	public BankAccount findByCompanyAndBankAndAccountTypeAndAccountCcyType(Company company, Company bank, Item accountType,Item accountCcyType) {
		return bankAccountRepository.findByCompanyAndBankAndAccountTypeAndAccountCcyType(company, bank, accountType, accountCcyType);
	}
	
	public List<Company> findCompanyBank(Company company) {
		return bankAccountRepository.findCompanyBank(company);
	}

	public List<BankAccount> findByBank(Company bank) {
		return bankAccountRepository.findByBank(bank);
	}

	public List<BankAccount> findAll() {
		return (List<BankAccount>) bankAccountRepository.findAll();
	}

	public void save(BankAccount bankAccount) {
		bankAccountRepository.save(bankAccount);
	}
	
	public void delete(BankAccount bankAccount) {
		bankAccountRepository.delete(bankAccount);
	}

}
