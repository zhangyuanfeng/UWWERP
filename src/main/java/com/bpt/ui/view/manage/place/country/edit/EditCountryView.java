package com.bpt.ui.view.manage.place.country.edit;

import com.bpt.entity.Country;

public interface EditCountryView {
  
	public void init(Integer id);
	
	public void back();
	
	public void initCountry(Country country);
	
	public void showInfo(String info);
	
	public void submitEnable();
}
