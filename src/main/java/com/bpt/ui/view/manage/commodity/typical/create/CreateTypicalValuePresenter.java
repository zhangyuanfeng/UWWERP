package com.bpt.ui.view.manage.commodity.typical.create;

import com.bpt.entity.CommodityTypicalValue;

public interface CreateTypicalValuePresenter {
	public CommodityTypicalValue getTypicalValue();

	public void init();
	
	public void submit();
	
	public CommodityTypicalValue findByTypicalValue(CommodityTypicalValue typicalValue);
}
