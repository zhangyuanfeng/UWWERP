package com.bpt.ui.view.manage.place.city.create;

import com.bpt.entity.City;
import com.bpt.entity.Country;

public interface CreateCityPresenter {
	
	public void init();
	
	public void initProvinceList(Country country);
	
	public void submit();
	
	public City getCity();
	
}
