package com.bpt.ui.view.manage.place.country.query;

import java.util.List;

import com.bpt.entity.Country;

/**
 * 查询国家视图接口
 * 
 * @author 宋永
 *
 */
public interface QueryCountrySheet{

	/**
	 * 展示查询出来的国家列表
	 * 
	 * @param countryList
	 */
	public void setCountryList(List<Country> countryList);


}
