package com.bpt.ui.view.manage.place.city.edit;

import java.util.List;

import com.bpt.entity.City;
import com.bpt.entity.Country;
import com.bpt.entity.Province;

public interface EditCityView {

	public void setProvinceList(List<Province> provinceList);

	public void setCountryList(List<Country> countryList);

	public void setCity(City city);

	public void showError(String info);
	
	public void init(Integer id);
	
	public void back();
	
	public void submitEnable();
}
