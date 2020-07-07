package com.bpt.repository;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.Item;

/**
 * @author 周昌旭
 *
 */
@Repository

public interface BankAccountRepository extends CrudRepository<BankAccount, Integer> {

	public BankAccount findById(Integer id);

	public List<BankAccount> findByCompany(Company company);

	public List<BankAccount> findByCompanyAndBank(Company company, Company bank);
	
	public List<BankAccount> findByCompanyAndBankAndAccountType(Company company, Company bank, Item accountType);
	
	public List<BankAccount> findByCompanyAndBankAndAccountCcyType(Company company, Company bank, Item accountCcyType);
	
	public List<BankAccount> findByCompanyAndBankAndAccountCcyTypeAndAccountType(Company company, Company bank, Item accountCcyType , Item accountType);

	@Query("select o from BankAccount o where o.company =?1 and o.bank = ?2 and o.accountType = ?3 and o.accountCcyType = ?4")
	public BankAccount findByCompanyAndBankAndAccountTypeAndAccountCcyType(Company company, Company bank, Item accountType,Item accountCcyType);
	
	@Query("select distinct bank from BankAccount where company = ?1")
	public List<Company> findCompanyBank(Company company);

	public List<BankAccount> findByBank(Company bank);

}
