package com.bpt.ui.view.manage.place.place.edit;

import java.util.List;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.entity.Place;
import com.bpt.entity.Province;

public interface EditPlaceView {
	
	public void init(Integer id);
	
	public void initPlace(Place item);
	
	public void  back();
	
	public void showInfo(String info);
	
	public void setProvinceList(List<Province> provinceList);

	public void setCountryList(List<Country> countryList);
	
	public void setCityList(List<City> CityList);
	
	public void submitEnable();
}
