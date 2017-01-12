package com.bpt.ui.view.manage.item.itemGroup.query;

public interface QueryItemGroupPresenter {

	/**
	 * 用于调用业务层查询并将结果通过视图展示的方法
	 * @param condition
	 */
	public void queryByCondition(String condition);

	
}
