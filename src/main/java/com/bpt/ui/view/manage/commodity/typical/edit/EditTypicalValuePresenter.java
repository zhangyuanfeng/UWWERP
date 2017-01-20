package com.bpt.ui.view.manage.commodity.typical.edit;

import com.bpt.entity.CommodityTypicalValue;

public interface EditTypicalValuePresenter {

	public CommodityTypicalValue getTypicalValue();

	public void init(Integer id);

	public void submit();
	
	public void delete();
	
	public CommodityTypicalValue findByTypicalValue(CommodityTypicalValue typicalValue);
}
