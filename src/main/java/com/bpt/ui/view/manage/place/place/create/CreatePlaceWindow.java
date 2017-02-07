package com.bpt.ui.view.manage.place.place.create;

import java.util.List;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Province;

public interface CreatePlaceWindow {
	public void showInfo(String info);

	public void setPlace(Place place);

	public void submitAfter();
	
	public void setProvinceList(List<Province> provinceList);

	public void setCountryList(List<Country> countryList);
	
	public void setCityList(List<City> CityList);
	
	public void submitEnable();
}
