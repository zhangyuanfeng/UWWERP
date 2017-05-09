package com.bpt.ui.view.company.create;

import java.util.Set;

import com.bpt.entity.Company;
import com.bpt.entity.ContractEventFile;

public interface CreateCompanyWindowPresenter {
	
	public void initNewCompanyWindow();
	
	public void newCompany(Company company,Set<ContractEventFile> contractEventFileList);
	
	public Company getCompany();

	public int countByCompanyCode(String companyCode);
	
	public int countByCompanyName(String companyName);
	
	public void initCompanyType(Integer companyTypeId);
}
