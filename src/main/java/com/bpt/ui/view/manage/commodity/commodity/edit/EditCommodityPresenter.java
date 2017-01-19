package com.bpt.ui.view.manage.commodity.commodity.edit;

import com.bpt.entity.Commodity;

public interface EditCommodityPresenter {

	public void initUI();

	public void initCommodity(Integer id);

	public void save();

	public Commodity getCommodity();

	public Commodity findByCommodity(String name);
}
