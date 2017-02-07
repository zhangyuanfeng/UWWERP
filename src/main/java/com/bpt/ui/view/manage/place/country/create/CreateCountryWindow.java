package com.bpt.ui.view.manage.place.country.create;

import com.bpt.entity.Country;

public interface CreateCountryWindow {
	
	public void setCountry(Country country);

	public void showError(String info);
	
	public void submitAfter();
	
	public void submitEnable();
}
