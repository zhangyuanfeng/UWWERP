package com.bpt.ui.view.manage.place.province.create;

import java.util.List;

import com.bpt.entity.Country;
import com.bpt.entity.Province;

public interface CreateProvinceWindow {
	public void setCountryList(List<Country> countryList);

	public void showError(String info);

	public void setProvince(Province province);

	public void submitAfter();
	
	public void submitEnable();
}
