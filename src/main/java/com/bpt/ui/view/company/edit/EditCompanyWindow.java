package com.bpt.ui.view.company.edit;

import java.util.List;

import com.bpt.entity.Company;
import com.bpt.entity.Item;

public interface EditCompanyWindow {

	public void submitAfter();

	public void initCompanyTypeComboBox(List<Item> itemList);
	
	public void initCompany(Company company, Item companyType);
	
	public void showInfo(String info);
	
	public void submitEnable();

	public EditCompanyWindowPresenter getPresenter();

}
