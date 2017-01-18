package com.bpt.ui.view.manage.place.province.edit;

import com.bpt.entity.Province;

public interface EditProvincePresenter {

	public void save();
	
	public void delete();
	
	public void findOne(Integer id);
	
	public Province getProvince();
}
