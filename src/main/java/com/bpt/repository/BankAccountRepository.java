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

	@Query("select distinct bank from BankAccount where company = ?1")
	public List<Company> findCompanyBank(Company company);

	public List<BankAccount> findByBank(Company bank);

}
