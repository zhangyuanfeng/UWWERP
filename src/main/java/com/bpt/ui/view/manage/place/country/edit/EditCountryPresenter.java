package com.bpt.ui.view.manage.place.country.edit;

import com.bpt.entity.Country;

public interface EditCountryPresenter {

	public void delete();
	
	public void findOne(Integer id);
	
	public void save();
		
	public Country getCountry();
}
