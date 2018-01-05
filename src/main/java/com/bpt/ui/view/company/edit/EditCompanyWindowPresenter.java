package com.bpt.ui.view.company.edit;

import java.util.List;
import java.util.Set;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Item;

public interface EditCompanyWindowPresenter {

	public void initUI();

	public void initCompany(Integer id);

	public void save(Set<ContractEventFile> contractEventFileList, List<BankAccount> bankAccounts,
			List<BankAccount> deleteBankAccounts);

	public Company getCompany();

	public Company findByCompanyTypeAndCompanyName(Item companyType, String companyName);

	public Company findByCompanyCode(String companyCode);

	public Company findByCompanyTypeAndCode(Item companyType, String code);

	public List<ContractEventFile> findByTypeAndId(Company company, String type);

	public List<BankAccount> findByCompany(Company company);
}
