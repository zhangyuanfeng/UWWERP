package com.bpt.ui.view.company.create;

import java.util.List;

import com.bpt.entity.Item;

public interface CreateCompanyWindow {

	public void submitAfter();

	public void setPresenter(CreateCompanyWindowPresenterImpl presenter);

	public void showInfo(String info);

	public void submitEnable();

	public void initCompanyTypeComboBox(List<Item> itemList);

	public void initCompanyType(Integer companyTypeId);

	public void addAfterInsertCompany(AfterInsertCompany afterInsertCompany);

}
