package com.bpt.ui.view.manage.place.country.query;

/**
 * 查询国家的展现者接口
 * 
 * @author 宋永
 *
 */
public interface QueryCountryPresenter {

	/**
	 * 用于调用业务层查询并将结果通过视图展示的方法
	 * @param condition
	 */
	public void queryByCondition(String condition);

	
}
