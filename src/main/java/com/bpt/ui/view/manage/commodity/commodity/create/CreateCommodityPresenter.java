package com.bpt.ui.view.manage.commodity.commodity.create;

import com.bpt.entity.Commodity;

public interface CreateCommodityPresenter {
	public void submit();

	public Commodity getCommodity();

	public void init();
	
	public Commodity findByCommodity(String name);
}
