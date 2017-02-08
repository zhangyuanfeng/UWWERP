package com.bpt.ui.view.company.edit;

import com.bpt.entity.Company;

public interface EditCompanyWindowPresenter {

	public void initUI();

	public void initCompany(Integer id);

	public void save();

	public Company getCompany();

	public Company findByCompanyName(String companyName);

	public Company findByCompanyCode(String companyCode);
}
