package com.bpt.ui.view.manage.place.place.edit;

import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Province;

public interface EditPlacePresenter {

	public void findOne(Integer id);
	
	public void initProvinceList(Country country);
	
	public void initCityList(Province province);
	
	public Place getPlace();
	
	public void save();
	
	public void delete();
}
