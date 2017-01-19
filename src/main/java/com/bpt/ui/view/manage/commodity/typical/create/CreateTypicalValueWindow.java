package com.bpt.ui.view.manage.commodity.typical.create;

import java.util.List;

import com.bpt.entity.Commodity;
import com.bpt.entity.CommodityTypicalValue;
import com.bpt.entity.PriceComponent;

public interface CreateTypicalValueWindow {
	public void setTypicalValue(CommodityTypicalValue typicalValue);

	public void submitAfter();

	public void initCommodity(List<Commodity> commodityList);
	public void initPriceComponent(List<PriceComponent> priceComponentList);

	public void showInfo(String info);
}
