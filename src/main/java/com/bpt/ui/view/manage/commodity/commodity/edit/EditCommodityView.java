package com.bpt.ui.view.manage.commodity.commodity.edit;

import java.util.List;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Country;
import com.bpt.entity.Item;
import com.bpt.entity.Port;

public interface EditCommodityView {

	public void submitAfter();

	public void initGroupComboBox(List<Item> groupList);

	public void initCountryComboBox(List<Country> countryList);

	public void initManufactoryComboBox(List<Company> manufactoryList);
	
	public void initPortComboxBox(List<Port> portList);

	public void showInfo(String info);

	public void initCommodity(Commodity commodity);
	
	public EditCommodityPresenter getPresenter();
	
	public void submitEnable();
}
