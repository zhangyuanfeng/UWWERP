package com.bpt.ui.view.company.edit;

import java.util.List;

import com.bpt.entity.Item;

public interface EditCompanyWindow {

	public void submitAfter();

	public void initCompanyTypeComboBox(List<Item> itemList);
	
	public void showInfo(String info);

	public EditCompanyWindowPresenter getPresenter();

}
