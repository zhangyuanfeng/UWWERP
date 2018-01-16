package com.bpt.ui.view.company.create;

import java.util.List;
import java.util.Set;

import com.bpt.entity.BankAccount;
import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;
import com.bpt.entity.Item;

public interface CreateCompanyWindowPresenter {

	public void initNewCompanyWindow();

	public void newCompany(Company company, Set<ContractEventFile> contractEventFileList,
			List<BankAccount> bankAccounts);

	public Company getCompany();

	public int countByCompanyCode(String companyCode, Item type);

	public int countByCompanyName(String companyName, Item type);

	public void initCompanyType(Integer companyTypeId);
}
