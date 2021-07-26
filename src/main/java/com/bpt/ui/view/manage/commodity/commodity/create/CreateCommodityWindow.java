package com.bpt.ui.view.manage.commodity.commodity.create;

import java.util.List;

import com.bpt.entity.Commodity;
import com.bpt.entity.Company;
import com.bpt.entity.Country;
import com.bpt.entity.Item;
import com.bpt.entity.Port;

public interface CreateCommodityWindow {
	public void initGroupComboBox(List<Item> groupList);

	public void initCountryComboBox(List<Country> countryList);

	public void initManufactoryComboBox(List<Company> manufactoryList);
	
	public void initPortComboxBox(List<Port> portList);
	
	public void initDescComboBox(List<String> descList);
	
	public void setCommodity(Commodity commodity);

	public void submitAfter();
	
	public void showInfo(String info);
	
	public void submitEnable();
}
