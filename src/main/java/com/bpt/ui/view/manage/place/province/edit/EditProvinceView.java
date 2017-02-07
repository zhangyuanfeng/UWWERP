package com.bpt.ui.view.manage.place.province.edit;

import java.util.List;

import com.bpt.entity.Country;
import com.bpt.entity.Province;

public interface EditProvinceView {
	
	public void init(Integer id);
	
	public void initCountry(Province province);
	
	public void initCountryCombox(List<Country> countryList);
	
	public void  back();
	
	public void showInfo(String info);
	
	public void submitEnable();
}
