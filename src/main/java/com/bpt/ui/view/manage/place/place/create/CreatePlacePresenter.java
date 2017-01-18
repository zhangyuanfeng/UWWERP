package com.bpt.ui.view.manage.place.place.create;

import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Province;

public interface CreatePlacePresenter {
	
	public void init();
	
	public void initProvinceList(Country country);
	
	public void initCityList(Province province);
	
	public void submit();
	
	public Place getPlace();
}
