package com.bpt.ui.view.manage.place.city.edit;

import com.bpt.entity.City;
import com.bpt.entity.Country;

public interface EditCityPresenter {
	public void init(Integer id);

	public void initProvinceList(Country country);

	public void submit();
	
	public void delete();

	public City getCity();
	
}
