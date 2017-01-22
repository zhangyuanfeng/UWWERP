package com.bpt.ui.view.company.create;

import com.bpt.entity.Company;

public interface CreateCompanyWindowPresenter {
	
	public void initNewCompanyWindow();
	
	public void newCompany(Company company);
	
	public Company getCompany();

	public int countByCompanyName(String companyName);
	
	public void initCompanyType(Integer companyTypeId);
}
